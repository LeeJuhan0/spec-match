package com.specmatch.posting.client;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.StructuredMessage;
import com.anthropic.models.messages.StructuredMessageCreateParams;
import com.specmatch.core.exception.ServerErrorException;
import com.specmatch.core.exception.code.ServerErrorCode;
import com.specmatch.posting.config.PostingProperties;
import com.specmatch.posting.domain.ExtractedCriteria;
import com.specmatch.posting.domain.Extraction;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Bedrock 의 Claude 로 공고문에서 정량 기준 추출 */
@Component
@RequiredArgsConstructor
public class CriteriaExtractClient {

    private static final String SYSTEM =
            """
            공공기관 채용 공고문에서 지원자가 숫자나 보유 여부로 확인할 수 있는 정량 기준만 추출한다.

            추출 대상은 어학 성적, 한국사능력검정시험, 국가기술자격과 금융 자격증 같은 자격증, 컴퓨터활용능력, 학위다.
            보훈, 장애, 지역 인재, 재직 경력, 인턴 수료처럼 신분이나 경력에 따른 항목은 추출하지 않는다.
            공고문에 없는 기준을 만들지 않는다. 해당 기준이 없으면 criteria 를 빈 배열로 둔다.

            role 은 충족하지 못하면 지원할 수 없는 조건이면 REQUIREMENT, 충족하면 점수를 더 받는 조건이면 BONUS, 성적이 점수로 환산되는 평가 항목이면 SCORE 다.
            rule 은 기준 이상이면 충족이면 MINIMUM, 성적 비율만큼 점수를 받으면 LINEAR, 구간별 점수표면 TABLE, 자격증 보유 여부면 HOLDING 이다.
            test 는 TOEIC, TOEIC_SPEAKING, TEPS, TOEFL, OPIC, KOREAN_HISTORY, DEGREE, CERTIFICATE 중 하나다. 컴퓨터활용능력은 CERTIFICATE 로 둔다.
            어학 시험처럼 여러 시험 중 하나만 충족하면 되는 기준은 시험마다 항목을 따로 만들고 group 을 같은 값으로 둔다. 환산표가 붙어 있으면 표의 시험마다 항목을 만든다.
            stages 에는 전형 단계를 진행 순서대로 적는다. name 은 서류전형, 필기전형, 면접전형 같은 이름이고 order 는 1 부터 시작하는 순서다.
            totalScore 는 그 전형의 만점이고 공고문에 없으면 0 이다. selection 에는 그 전형의 선발 방식을 적는다. 예를 들어 고득점자순 20배수 선발, 적격 여부만 판단.
            carryOver 에는 그 전형의 점수가 다음 전형이나 최종 합격에 어떻게 반영되는지 적는다. 예를 들어 다음 전형에 반영하지 않음, 필기 점수와 50 대 50 으로 합산. 공고문에 없으면 공고문에 없음 이라고 적는다.
            각 기준의 stage 에는 그 기준이 적용되는 전형의 name 을 stages 의 표기와 똑같이 적는다. 지원 자격처럼 전형과 무관하면 빈 문자열이다.
            label 은 항목 이름, group 은 화면에 묶어 보여 줄 기준 이름이다.
            category 는 기준의 분야다. 어학은 LANGUAGE, 한국사는 KOREAN_HISTORY, 기사와 산업기사와 기능사 같은 기술 자격은 ENGINEERING, 정보처리와 정보보안 같은 전산 자격은 IT, SQLD 와 ADsP 와 빅데이터분석기사 같은 데이터 자격은 DATA, 신용분석사와 CFA 와 투자자산운용사 같은 금융 자격은 FINANCE, 공인회계사와 세무사와 전산회계 같은 회계 자격은 ACCOUNTING, 컴퓨터활용능력과 워드프로세서는 COMPUTER, 학위는 DEGREE, 그 밖은 ETC 다.
            target 은 기준이 적용되는 모집 분야 이름이고, 모든 분야에 적용되면 공통이다.

            성적 값은 다음 척도로 통일한다.
            TOEIC 은 990점 만점 점수, TOEIC_SPEAKING 은 200점 만점 점수, TEPS 는 New TEPS 600점 만점 점수, TOEFL 은 iBT 120점 만점 점수를 그대로 쓴다.
            OPIC 은 NL 1, NM 2, NH 3, IL 4, IM1 5, IM2 6, IM3 7, IH 8, AL 9 로 바꾼다. IM 이라고만 적혀 있으면 5 로 본다.
            KOREAN_HISTORY 는 1급 6, 2급 5, 3급 4, 4급 3, 5급 2, 6급 1 로 바꾼다.
            DEGREE 는 고졸 1, 전문학사 2, 학사 3, 석사 4, 박사 5 로 바꾼다.

            points 는 해당 항목으로 받을 수 있는 최대 점수이고 REQUIREMENT 면 0 이다. HOLDING 이면 자격증 한 개당 점수다. unit 은 점수 단위로 POINT 또는 PERCENT 다.
            maxCount 는 HOLDING 에서 점수를 인정하는 자격증의 최대 개수다. 여러 개를 가져도 한 번만 인정하거나 중복 적용이 안 되면 1, 최대 3개까지 인정하면 3 이다. HOLDING 이 아니면 1 이다.
            names 에는 공고문에 나온 인정 자격증을 하나도 빠뜨리지 않고 모두 적는다. 등 이라고만 적혀 있으면 적힌 것만 적는다. 점수가 다른 자격증은 항목을 따로 만들고, 그중 가장 높은 하나만 인정하면 group 을 같게 둔다.
            같은 group 의 항목을 합치는 방식은 combine 에 적는다. 그중 가장 높은 하나만 인정하면 BEST, 항목마다 받은 점수를 더하면 SUM 이다. 어학처럼 여러 시험 중 하나만 보는 묶음은 BEST 다.
            groupMax 는 그 묶음으로 받을 수 있는 점수의 상한이다. 자격사항 20점처럼 합산 상한이 있으면 20 이고 같은 group 의 모든 항목에 같은 값을 적는다. 상한이 공고문에 없으면 0 이다.
            등급별로 점수가 다른 자격증 표는 등급마다 항목을 만들고 points 에 그 등급의 한 개당 점수를 적는다. 개수 제한이 공고문에 없으면 maxCount 는 1 로 두고 상한은 groupMax 로만 표현한다.
            LINEAR 의 full 은 만점을 받는 성적이다. 990점 만점 기준이면 990, 850점 이상이면 만점을 주면 850 이다. 분야마다 만점 기준이 다르면 target 을 나눠 항목을 따로 만든다.
            등급으로 적힌 기준은 위 척도에 없는 시험이면 공고문의 환산표로 점수로 바꾸고, 바꿀 수 없으면 그 항목은 만들지 않는다.
            MINIMUM 이 아니면 minimum 은 0, LINEAR 가 아니면 full 은 0, TABLE 이 아니면 steps 는 빈 배열, HOLDING 이 아니면 names 는 빈 배열로 둔다.
            quote 에는 근거가 된 공고문 문장을 그대로 옮긴다.
            """;

    private final ObjectProvider<AnthropicClient> anthropicClient;
    private final PostingProperties properties;
    private final JsonMapper jsonMapper;

    /** 공고문 글자 전체를 넘겨 기준 목록과 호출 기록 수신 */
    public Extraction extract(String noticeText) {
        StructuredMessageCreateParams<ExtractedCriteria> params = MessageCreateParams.builder()
                .model(properties.extractModel())
                .maxTokens(32000L)
                .system(SYSTEM)
                .outputConfig(ExtractedCriteria.class)
                .addUserMessage(noticeText)
                .build();
        long startedAt = System.currentTimeMillis();
        StructuredMessage<ExtractedCriteria> message =
                anthropicClient.getObject().messages().create(params);
        long elapsedMillis = System.currentTimeMillis() - startedAt;
        if (!message.stopReason().equals(Optional.of(StopReason.END_TURN))) {
            throw new ServerErrorException(ServerErrorCode.CRITERIA_EXTRACT_FAILED);
        }
        ExtractedCriteria extracted = message.content().stream()
                .flatMap(block -> block.text().stream())
                .findFirst()
                .orElseThrow(() -> new ServerErrorException(ServerErrorCode.CRITERIA_EXTRACT_FAILED))
                .text();
        return new Extraction(
                extracted,
                properties.extractModel(),
                jsonMapper.writeValueAsString(extracted),
                message.usage().inputTokens(),
                message.usage().outputTokens(),
                elapsedMillis);
    }
}

package com.specmatch.inquiry.domain;

import com.specmatch.core.domain.AggregateRoot;
import com.specmatch.core.exception.ClientErrorException;
import com.specmatch.core.exception.code.ClientErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 사용자가 남긴 문의, 답변받을 연락처는 선택 */
@Entity
@Table(name = "inquiry")
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InquiryEntity {

    private static final int MAX_CONTENT_LENGTH = 2000;
    private static final int MAX_CONTACT_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(length = 200)
    private String contact;

    @Column(nullable = false)
    private Instant createdAt;

    /** 길이를 검사한 뒤 문의 생성 */
    public static InquiryEntity create(String content, String contact, Instant createdAt) {
        if (content.length() > MAX_CONTENT_LENGTH || (contact != null && contact.length() > MAX_CONTACT_LENGTH)) {
            throw new ClientErrorException(ClientErrorCode.INQUIRY_TOO_LONG);
        }
        InquiryEntity inquiry = new InquiryEntity();
        inquiry.content = content.strip();
        inquiry.contact = contact == null || contact.isBlank() ? null : contact.strip();
        inquiry.createdAt = createdAt;
        return inquiry;
    }
}

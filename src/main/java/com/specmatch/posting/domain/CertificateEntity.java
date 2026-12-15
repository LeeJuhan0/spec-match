package com.specmatch.posting.domain;

import com.specmatch.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 자격증 마스터, 공고에서 추출한 이름으로 쌓는다 */
@Entity
@Table(name = "certificate")
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CertificateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String normalizedName;

    /** 이름으로 자격증 생성, 비교용 이름을 함께 둔다 */
    public static CertificateEntity create(String name) {
        CertificateEntity certificate = new CertificateEntity();
        certificate.name = name.strip();
        certificate.normalizedName = normalize(name);
        return certificate;
    }

    /** 같은 자격증 판단용 정규화, 공백 제거와 소문자 */
    public static String normalize(String name) {
        return name.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }
}

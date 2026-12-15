package com.specmatch.posting.client;

import com.specmatch.core.exception.ServerErrorException;
import com.specmatch.core.exception.code.ServerErrorCode;
import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

/** 공고문 PDF 에서 글자 추출, DB 에 넣을 수 없는 널 문자는 지운다 */
@Component
public class NoticePdfReader {

    private static final int MIN_TEXT_LENGTH = 500;

    /** 글자가 거의 없는 스캔본은 예외 */
    public String read(byte[] pdf) {
        String text = extract(pdf);
        if (text.strip().length() < MIN_TEXT_LENGTH) {
            throw new ServerErrorException(ServerErrorCode.NOTICE_TEXT_UNREADABLE);
        }
        return text;
    }

    private String extract(byte[] pdf) {
        try (PDDocument document = Loader.loadPDF(pdf)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document).replace("\u0000", "");
        } catch (IOException e) {
            throw new ServerErrorException(ServerErrorCode.NOTICE_TEXT_UNREADABLE, e);
        }
    }
}

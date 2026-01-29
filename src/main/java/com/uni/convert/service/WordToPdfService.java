package com.uni.convert.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.uni.convert.util.FileUtil;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

@Service
public class WordToPdfService {

    private static final Logger log = LoggerFactory.getLogger(WordToPdfService.class);

    public File convert(MultipartFile file) throws Exception {

        log.debug("Starting Word to PDF conversion");

        String originalName = file.getOriginalFilename();
        String baseName = originalName.substring(0, originalName.lastIndexOf('.'));

        String outputName =
                FileUtil.cleanFileName(baseName) + "_converted.pdf";

        File pdfFile = FileUtil.createTempFile(outputName);

        try (XWPFDocument wordDoc = new XWPFDocument(file.getInputStream());
             FileOutputStream fos = new FileOutputStream(pdfFile)) {

            Document pdf = new Document();
            PdfWriter.getInstance(pdf, fos);
            pdf.open();

            wordDoc.getParagraphs()
                    .forEach(p -> {
                        try {
                            pdf.add(new Paragraph(p.getText()));
                        } catch (DocumentException e) {
                            log.error("Error while writing paragraph", e);
                            throw new RuntimeException(e);
                        }
                    });

            pdf.close();
        }
        log.info("PDF created at {}", pdfFile.getAbsolutePath());
        return pdfFile;
    }
}

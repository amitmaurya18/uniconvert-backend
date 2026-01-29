package com.uni.convert.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfCopy;
import com.itextpdf.text.pdf.PdfReader;
import com.uni.convert.util.FileUtil;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

@Service
public class PdfToolService {

    public File mergePdf(MultipartFile[] files) throws Exception {

        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("No PDF files provided");
        }

        String firstName = files[0].getOriginalFilename();
        String baseName = firstName != null && firstName.contains(".")
                ? firstName.substring(0, firstName.lastIndexOf('.'))
                : "merged";

        File output = FileUtil.createTempFile(
                FileUtil.cleanFileName(baseName) + "_merged.pdf"
        );

        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, new FileOutputStream(output));
        document.open();

        for (MultipartFile file : files) {
            PdfReader reader = new PdfReader(file.getBytes());
            int pages = reader.getNumberOfPages();

            for (int i = 1; i <= pages; i++) {
                copy.addPage(copy.getImportedPage(reader, i));
            }
            reader.close();
        }

        document.close();
        return output;
    }

    public File splitPdf(MultipartFile file, int fromPage, int toPage) throws Exception {

        if (fromPage > toPage) {
            throw new IllegalArgumentException("Invalid page range");
        }

        String originalName = file.getOriginalFilename();
        String baseName = originalName != null && originalName.contains(".")
                ? originalName.substring(0, originalName.lastIndexOf('.'))
                : "split";

        File output = FileUtil.createTempFile(
                FileUtil.cleanFileName(baseName) + "_split.pdf"
        );

        PdfReader reader = new PdfReader(file.getBytes());
        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, new FileOutputStream(output));
        document.open();

        for (int i = fromPage; i <= toPage && i <= reader.getNumberOfPages(); i++) {
            copy.addPage(copy.getImportedPage(reader, i));
        }

        document.close();
        reader.close();

        return output;
    }

}

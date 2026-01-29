package com.uni.convert.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.PdfWriter;
import com.uni.convert.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;

@Service
public class ImageToPdfService {

    private static final Logger log =
            LoggerFactory.getLogger(ImageToPdfService.class);

    public File convertMultiple(MultipartFile[] files) throws Exception {

        log.info("Starting Image to PDF conversion");

        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("No images provided");
        }

        String firstFileName = files[0].getOriginalFilename();

        String baseName = "images";
        if (firstFileName != null && firstFileName.contains(".")) {
            baseName = firstFileName.substring(0, firstFileName.lastIndexOf('.'));
        }

        String outputFileName =
                FileUtil.cleanFileName(baseName) + "_converted.pdf";

        File pdfFile = FileUtil.createTempFile(outputFileName);

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
        document.open();

        for (MultipartFile file : files) {

            BufferedImage bufferedImage =
                    ImageIO.read(new ByteArrayInputStream(file.getBytes()));

            if (bufferedImage == null) {
                log.warn("Skipping unsupported image: {}", file.getOriginalFilename());
                continue;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "jpg", baos);

            Image image = Image.getInstance(baos.toByteArray());
            image.scaleToFit(500, 700);
            image.setAlignment(Image.ALIGN_CENTER);

            document.add(image);
            document.newPage();
        }

        document.close();

        log.info("Image to PDF conversion successful: {}", pdfFile.getName());
        return pdfFile;
    }

}

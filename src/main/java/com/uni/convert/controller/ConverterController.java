package com.uni.convert.controller;


import com.uni.convert.model.ApiResponse;
import com.uni.convert.service.ImageToPdfService;
import com.uni.convert.service.PdfToolService;
import com.uni.convert.service.WordToPdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;

@RestController
@RequestMapping("/api/convert")
public class ConverterController {

    private static final Logger log = LoggerFactory.getLogger(ConverterController.class);

    @Autowired
    private WordToPdfService wordService;

    @Autowired
    private ImageToPdfService imageService;

    @Autowired
    private PdfToolService pdfToolService;

    @PostMapping("/word-to-pdf")
    public ApiResponse wordToPdf(@RequestParam MultipartFile file) throws Exception {
        log.info("Received Word to PDF conversion request");
        log.info("File name: {}, Size: {} bytes", file.getOriginalFilename(), file.getSize());
        File pdf = wordService.convert(file);
        log.info("Conversion successful. Generated file: {}", pdf.getName());
        return new ApiResponse("Converted successfully", pdf.getName());
    }

    @PostMapping("/images-to-pdf")
    public ApiResponse imagesToPdf(@RequestParam("files") MultipartFile[] files) throws Exception {

        log.info("Received multiple images to PDF request");
        log.info("Total files: {}", files.length);

        File pdf = imageService.convertMultiple(files);
        return new ApiResponse("Converted successfully", pdf.getName());
    }


    @GetMapping("/download/{fileName}")
    public ResponseEntity<byte[]> download(@PathVariable String fileName) throws Exception {

        File file = new File("temp-files/" + fileName);

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        byte[] data = java.nio.file.Files.readAllBytes(file.toPath());

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .body(data);
    }

    @PostMapping("/merge-pdf")
    public ApiResponse mergePdf(@RequestParam("files") MultipartFile[] files) throws Exception {
        File merged = pdfToolService.mergePdf(files);
        return new ApiResponse("Merged successfully", merged.getName());
    }

    @PostMapping("/split-pdf")
    public ApiResponse splitPdf(@RequestParam("file") MultipartFile file, @RequestParam int fromPage, @RequestParam int toPage) throws Exception {

        File split = pdfToolService.splitPdf(file, fromPage, toPage);
        return new ApiResponse("Split successfully", split.getName());
    }

}

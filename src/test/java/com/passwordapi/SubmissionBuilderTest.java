package com.passwordapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileWriter;
import java.util.zip.ZipFile;
import static org.junit.jupiter.api.Assertions.*;

class SubmissionBuilderTest {

    private File dictFile;
    private File cvFile;

    @BeforeEach
    void setUp() throws Exception {
        dictFile = File.createTempFile("dict", ".txt");
        try (FileWriter fw = new FileWriter(dictFile)) {
            fw.write("password\n");
        }

        cvFile = new File("cv.pdf");
        try (FileWriter fw = new FileWriter(cvFile)) {
            fw.write("FAKE PDF CONTENT");
        }
    }

    @Test
    void testBuild_createsZip() throws Exception {
        SubmissionBuilder builder = new SubmissionBuilder();
        File zip = builder.build(dictFile);

        assertTrue(zip.exists(), "ZIP file should be created");
        try (ZipFile zf = new ZipFile(zip)) {
            assertTrue(zf.stream().anyMatch(e -> e.getName().contains("cv.pdf")),
                    "ZIP should contain CV");
        }
    }
}

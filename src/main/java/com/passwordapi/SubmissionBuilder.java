package com.passwordapi;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Builds the ZIP archive for submission, containing:
 * <ul>
 *   <li>The candidate's CV</li>
 *   <li>The generated dictionary file</li>
 *   <li>The source code of this project</li>
 * </ul>
 *
 * <p>
 * The ZIP file is later uploaded to the recruitment endpoint.
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * File zip = new SubmissionBuilder().build(new File("dict.txt"));
 * System.out.println("Created submission file: " + zip.getAbsolutePath());
 * }</pre>
 *
 * @author itwizz
 * @version 1.0.0
 */
public class SubmissionBuilder {

    /**
     * Creates the ZIP file for submission.
     *
     * @param dictFile The generated dictionary file to include
     * @return A {@link File} reference to the created ZIP archive
     * @throws Exception if any I/O error occurs during ZIP creation
     */
    public File build(File dictFile) throws Exception {
        File zipFile = new File("submission.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {

            // Add all files into the zipped file.
            addFileToZip(zos, dictFile);
            addFileToZip(zos, new File("cv.pdf"));
            addFileToZip(zos, new File("README.md"));
            addFileToZip(zos, new File("pom.xml"));
            addFileToZip(zos, new File("warp-logo.svg"));

            // Add source folder
            Files.walk(new File("src").toPath())
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            addFileToZip(zos, path.toFile());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
        }
        return zipFile;
    }

    /**
     * Adds a file to the ZIP output stream.
     *
     * @param zos  The target {@link ZipOutputStream}
     * @param file The file to add
     * @throws Exception if an I/O error occurs
     */
    private void addFileToZip(ZipOutputStream zos, File file) throws Exception {
        zos.putNextEntry(new ZipEntry(file.getPath()));
        Files.copy(file.toPath(), zos);
        zos.closeEntry();
    }
}

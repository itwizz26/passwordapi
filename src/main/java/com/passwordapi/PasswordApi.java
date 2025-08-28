package com.passwordapi;

import java.io.File;

/**
 * Password API class.
 * 
 * @author @itwizz
 * @version 1.0.0
 */
public class PasswordApi {
    private static final String Url = "http://recruitment.warpdevelopment.co.za/api/authenticate";
    private static final String Username = "John";

    /**
     * Application entry point.
     *
     * @param args
     */
    public static void main(String[] args) {
        System.out.println("Password REST API!");

        try {
            // Generate the password dictionary file.
            System.out.println("Generating dictionary file...");
            File dictFile = new GenerateDictionary().generate();

            // Brute-force the authentication.
            System.out.println("Authenticating user...");
            Authenticator auth = new Authenticator(Url, Username);
            String uploadUrl = auth.tryPasswords(dictFile);

            if (uploadUrl == null) {
                System.err.println("The password was not found...");
                return;
            }

            // Create the zipped file.
            System.out.println("Creating zipped file...");
            File zip = new SubmissionBuilder().build(dictFile);

            System.out.println("Uploading zipped file...");
            new Uploader().upload(uploadUrl, zip);
            System.out.println("SUCCESS: Done!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

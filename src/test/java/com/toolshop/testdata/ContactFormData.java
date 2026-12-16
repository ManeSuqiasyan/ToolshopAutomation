package com.toolshop.testdata;

/** Immutable test data for the Contact form. */
public record ContactFormData(String firstName, String lastName, String email, String message) {
    public static ContactFormData valid(String email) {
        return new ContactFormData(
                "QA",
                "Automation",
                email,
                "Automated test message for the contact form validation flow.");
    }
}

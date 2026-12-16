package com.toolshop.tests;

import com.toolshop.framework.BaseUiTest;
import com.toolshop.pages.ContactPage;
import com.toolshop.testdata.ContactFormData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UI tests use ContactPage instead of locating page elements directly. */
class ContactFormTests extends BaseUiTest {
    private ContactPage contactPage;

    @BeforeEach
    void openContactPage() {
        contactPage = new ContactPage(driver, wait).open();
    }

    @Test
    @DisplayName("CT-01 — Contact ձևի դաշտերը ցուցադրվում են")
    void contactFormShowsAllRequiredFields() {
        assertTrue(contactPage.isFormDisplayed());
    }

    @Test
    @DisplayName("CT-02 — Դատարկ պարտադիր դաշտերը ցույց են տալիս վավերացման սխալ")
    void emptyFormShowsRequiredFieldErrors() {
        contactPage.submit();

        assertRequiredError("first-name");
        assertRequiredError("last-name");
        assertRequiredError("email");
        assertRequiredError("subject");
        assertRequiredError("message");
    }

    @Test
    @DisplayName("CT-03 — Սխալ email-ը չի ընդունվում")
    void invalidEmailIsRejected() {
        contactPage.fill(ContactFormData.valid("not-an-email")).submit();

        assertFalse(contactPage.getEmailValidationError().isBlank(),
                "Email դաշտի համար պետք է սխալ ցուցադրվի");
        assertFalse(contactPage.hasSuccessMessage(),
                "Անվավեր email-ով ձևը չպետք է հաջող ավարտվի");
    }

    @Test
    @DisplayName("CT-04 — Վավեր տվյալներով կապի հարցումն ուղարկվում է")
    void validContactRequestShowsConfirmation() {
        contactPage.fill(ContactFormData.valid("qa.automation@example.com")).submit();

        String confirmation = contactPage.getSuccessMessage().toLowerCase();
        assertTrue(confirmation.contains("thank") || confirmation.contains("success"),
                "Հաջող ուղարկումից հետո պետք է հաստատման հաղորդագրություն երևա");
    }

    private void assertRequiredError(String field) {
        assertTrue(contactPage.getValidationError(field).toLowerCase().contains("required"),
                field + " դաշտը պետք է նշվի որպես պարտադիր");
    }
}

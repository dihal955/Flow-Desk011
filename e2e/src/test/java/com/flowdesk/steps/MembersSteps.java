package com.flowdesk.steps;

import com.flowdesk.pages.BoardPage;
import com.flowdesk.pages.MembersModal;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MembersSteps {

    @When("I open the members modal")
    public void iOpenTheMembersModal() {
        new BoardPage(Hooks.driver).openMembersModal();
    }

    @Then("the member {string} should be listed with role {string}")
    public void theMemberShouldBeListedWithRole(String name, String role) {
        MembersModal modal = new MembersModal(Hooks.driver);
        String row = modal.getMemberRow(name);
        assertTrue(row != null, "Member '" + name + "' was not found in the members list");
        assertTrue(row.toLowerCase().contains(role.toLowerCase()),
                "Expected role '" + role + "' for member '" + name + "' but row was: " + row);
    }

    @When("I try to invite {string} as {string}")
    public void iTryToInviteAs(String email, String role) {
        MembersModal modal = new MembersModal(Hooks.driver);
        modal.invite(email, role);
    }

    @Then("I should see the invite error {string}")
    public void iShouldSeeTheInviteError(String expected) {
        String toast = new MembersModal(Hooks.driver).getLastErrorToast();
        assertTrue(toast.contains(expected),
                "Expected error toast containing '" + expected + "' but got: '" + toast + "'");
    }
}
package com.cyecize.skatefixers.web;

import com.cyecize.skatefixers.BaseIt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class TwigRenderingIntegrationTests extends BaseIt {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void homePageShouldRenderTwigTemplateWithCsrf() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(containsString("Skate Fixers")))
                .andExpect(content().string(containsString("var CSRF_HEADER = 'X-CSRF-TOKEN';")));
    }

    @Test
    public void loginPageShouldRenderTwigTemplateAndCsrfInput() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    public void staticPagesShouldRenderTwigTemplates() throws Exception {
        mockMvc.perform(get("/about")).andExpect(status().isOk());
        mockMvc.perform(get("/contacts")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }
}

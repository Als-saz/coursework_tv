package ru.coursework.tvchanel.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ads")
public class LegacyAdsRedirectController {

    @GetMapping("/**")
    public String redirectAds() {
        return "redirect:/adblocks";
    }
}

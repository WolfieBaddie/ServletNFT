package com.t2404e.nftservlet.controller;

import com.t2404e.nftservlet.annotation.Controller;
import com.t2404e.nftservlet.annotation.GetMapping;
import com.t2404e.nftservlet.annotation.RequestMapping;

@Controller
@RequestMapping("/test")
public class TestController {
    @GetMapping("")
    public String test() {
        return "test";
    }
}

package com.xidada.PayCenter.controller;



import com.xidada.PayCenter.intf.DO.ResponseDO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("")
public class HomeController {

     @GetMapping("/home")
     @ResponseBody
     public ResponseDO showHome(){
         return ResponseDO.success("hello world");
     }

    @GetMapping("")
    public String showHome(HttpServletRequest request){
        return "index";
    }

}

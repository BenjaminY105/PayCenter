package com.xidada.PayCenter.controller;



import com.xidada.PayCenter.controller.utils.CookieUtil;
import com.xidada.PayCenter.controller.utils.UserUtils;
import com.xidada.PayCenter.intf.DO.ResponseDO;
import com.xidada.PayCenter.intf.constant.CookieConstant;
import com.xidada.PayCenter.intf.constant.KeyConstant;
import com.xidada.PayCenter.intf.entity.User;
import com.xidada.PayCenter.intf.service.UserService;
import com.xidada.PayCenter.intf.utils.security.MD5Signature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/u/login")
@Slf4j
public class LoginController extends BaseController {

    @Resource
    private UserService userService;

    @GetMapping("")
    public String showLogin(String callback, Model model, HttpServletRequest request) throws Exception {

        //1 callback ,
        log.info("callback =:" + callback);
        //参数校验
        String call = StringUtils.isEmpty(callback)?INDEX_PAGE:callback;
        //判断一下已经登录，如果已经登录 -》 callback
        //判断用户是不是已经判断， -》callback
        //2 如果当前用户已经登录 -》直接跳callback
        int userId = UserUtils.dealuser(DOMAIN, request);
        if(userId != 0){
            //页面接口跳页面 web
            return "redirect:" + call;
        }

        model.addAttribute("callback", callback);
        return "login";
    }

     @PostMapping("/verify")
     @ResponseBody
     public ResponseDO verify(String userName,  String password, HttpServletResponse response) throws Exception {
         log.info("userName = :{}, password=:{} " ,userName , password);
        //1 参数校验
         // 用户名查询 【用户 -》id mobile userName】, password验签  md5
         User user = userService.loadByName(userName);
         if(user == null){
             return ResponseDO.fail("用户不存在");
         }
         // 生成token -》 userId 【jjwt 】
        // 生成token  cookies
         if(MD5Signature.verify(password, user.getPassword(), KeyConstant.MD5_KEY)){
             String token = user.getId() + "_" + MD5Signature.sign(user.getId() + "", KeyConstant.MD5_KEY);

             //前端 ->token
             CookieUtil.addCookie(CookieConstant.LOGIN_TOKEN, token, DOMAIN, response);
             return ResponseDO.success(token);
         }else{
             return ResponseDO.fail("用户名或密码不正确");
         }
     }


}

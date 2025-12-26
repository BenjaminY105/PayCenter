package com.xidada.PayCenter.controller;


import com.xidada.PayCenter.controller.utils.IPUtil;
import com.xidada.PayCenter.controller.utils.UserUtils;
import com.xidada.PayCenter.intf.DO.PayBizInfoDO;
import com.xidada.PayCenter.intf.DO.ResponseDO;
import com.xidada.PayCenter.intf.entity.PayOrder;
import com.xidada.PayCenter.intf.entity.VipOrder;
import com.xidada.PayCenter.intf.enums.BizEnum;
import com.xidada.PayCenter.intf.enums.OrderStatusEnum;
import com.xidada.PayCenter.intf.enums.PlatformEnum;
import com.xidada.PayCenter.intf.service.VipOrderService;
import com.xidada.PayCenter.intf.utils.HttpClientUtils;
import com.xidada.PayCenter.intf.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/vip/order")
@Slf4j
public class VipOrderController extends BaseController {

    @Resource
    private VipOrderService vipOrderService;

    @GetMapping("/toPay")
    public String showLogin( Model model, HttpServletRequest request) throws Exception {

        log.info("to pay vip order");

        // 1 登录
        int userId = UserUtils.dealuser(DOMAIN, request);
        if(userId == 0){
            //页面接口跳页面
            return "redirect:" + "/u/login?callback=/vip/order/toPay";
        }
        //2

        model.addAttribute("goods", "10月超值特惠");
        model.addAttribute("amount", "98");
        return "vipOrder";
    }

     @PostMapping("/ajax/toPay")
     @ResponseBody
     public ResponseDO payOrder(BigDecimal amount, HttpServletRequest request) throws Exception {
         log.info("to pay vip order , amount =: "  + amount);

         // 参数校验  + 接口幂等
         if(amount.compareTo(BigDecimal.ZERO) == -1 ){
             return ResponseDO.fail("参数不正确");
         }
         // 登录
         int userId = UserUtils.dealuser(DOMAIN, request);
         if(userId == 0){
             return ResponseDO.fail(NOT_LOGIN);
         }
         // 1 insert vipOrder
         VipOrder vipOrder = new VipOrder();
         vipOrder.setUserId(userId);
         vipOrder.setStatus(OrderStatusEnum.NotPay.getId());
         vipOrder.setAmount(amount);
         vipOrderService.insert(vipOrder);

         // 2 调用pay Order的下单接口 ，返回payOrderId json
         PayOrder order = new PayOrder();
         order.setUserId(userId);
         order.setAmount(vipOrder.getAmount());
         order.setBizId(BizEnum.VIP.getId());
         order.setBizOrderId(vipOrder.getId());
         order.setStatus(OrderStatusEnum.NotPay.getId());
         order.setCallbackUrl("/vip/order/orderCallback");
         order.setReturnUrl("/vip/order/toPay");
         order.setPlatformId(PlatformEnum.PC.getId());
         order.setTitle("VIP订单" + vipOrder.getId());
         order.setMsg("发起支付");
         order.setUserIp(IPUtil.getRequestIP(request));

         String json = JsonUtils.toStr(order);
         Map<String ,String > map = JsonUtils.convert2Map(json);

         String ret = HttpClientUtils.executePostHttpClientUTF("http://127.0.0.1:8080/pay/order/create", map );

         log.info("to pay order , ret =:" + ret);

         return (ResponseDO) JsonUtils.convert(ret, ResponseDO.class);

     }

    @PostMapping("/orderCallback")
    @ResponseBody
    public boolean callback(PayBizInfoDO infoDO, HttpServletRequest request){
        VipOrder order = vipOrderService.loadById(infoDO.getBizOrderId());
        //
        if(order == null){
            return false;
        }
        if( order.getStatus() != OrderStatusEnum.PaySuccess.getId()){
            //更新
            order.setStatus(OrderStatusEnum.PaySuccess.getId());
            vipOrderService.update(order);
        }

        return  true;

    }


}

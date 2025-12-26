package com.xidada.PayCenter.controller.pay;



import com.xidada.PayCenter.controller.BaseController;
import com.xidada.PayCenter.controller.utils.UserUtils;
import com.xidada.PayCenter.intf.DO.PayChannelDO;
import com.xidada.PayCenter.intf.DO.PayUnipayDO;
import com.xidada.PayCenter.intf.DO.ResponseDO;
import com.xidada.PayCenter.intf.entity.PayOrder;
import com.xidada.PayCenter.intf.entity.PayUnipay;
import com.xidada.PayCenter.intf.enums.*;
import com.xidada.PayCenter.intf.service.pay.PayOrderService;
import com.xidada.PayCenter.intf.service.pay.PayUnipayService;
import com.xidada.PayCenter.intf.utils.HttpClientUtils;
import com.xidada.PayCenter.intf.utils.JsonUtils;
import com.xidada.PayCenter.intf.utils.idempotent.Idempotent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/pay/unipay")
@Slf4j
public class PayUnipayController extends BaseController {

    @Resource
    private PayOrderService payOrderService;
    @Resource
    private PayUnipayService payUnipayService;


    @GetMapping("/{orderId}")
    public String toPay(@PathVariable int orderId , Model model, HttpServletRequest request ) throws Exception {
        log.info("to pay vip order" );
        if(orderId <=0 ){
            return "redirect:/";
        }
        //判断登录
        int userId = UserUtils.dealuser(DOMAIN,request);
        if (userId == 0) {
            //跳到登录
            return "redirect:/u/login?callback=/class/order/toPay";
        }


        PayOrder payOrder = payOrderService.loadById(orderId);
        //如果是null，或者是订单状态不是未支付
        if (payOrder == null || payOrder.getUserId() != userId || payOrder.getStatus() != OrderStatusEnum.NotPay.getId()) {
            log.warn("fail to validateOrder");
            return "redirect:/";
        }


        //1 依次判断支付要素
        //      List<CouponUserDO> couponUserList = couponUserService.loadByUserIdAndAmount(userId, BizEnum.VIP , 1, 10);


        model.addAttribute("order", payOrder);
        model.addAttribute("couponList", null);

        return "cashier" ;

    }

    @PostMapping("/ajax/toPay")
    @ResponseBody
    @Idempotent
    public ResponseDO pay(PayUnipayDO unipayDO, HttpServletRequest request) throws Exception {
        log.info("to pay unipay , unipay =:" +  unipayDO );

        // 登录
        int userId = UserUtils.dealuser(DOMAIN, request);
        if(userId == 0){
            return ResponseDO.fail(NOT_LOGIN);
        }

        unipayDO.setUserId(userId);

        // 校验
        String ret = validate(unipayDO);
        if(!StringUtils.equals(ret, SUCCESS)){
            log.info("123" + ret);
            return ResponseDO.fail(ret);
        }
        //2 入库
        PayUnipay unipay = new PayUnipay();
        unipay.setAmount(unipayDO.getAmount());
        unipay.setCouponId(0);
        unipay.setOrderId(unipayDO.getOrderId());
        unipay.setPayChannel(unipayDO.getPayChannel());
        unipay.setPayMethod(unipayDO.getPayMethod());
        unipay.setUserId(unipayDO.getUserId());

        payUnipayService.insert(unipay);

        unipayDO.setUnipayId(unipay.getId());

        // 3 调用下一层，第一轮是渠道域，返回url
//        PayChannelDO channelDO = new PayChannelDO();
//        channelDO.setAmount(unipayDO.getAmount());
//        channelDO.setOrderId(unipayDO.getOrderId());
//        channelDO.setPayChannel(unipayDO.getPayChannel());
//        channelDO.setPayMethod(unipayDO.getPayMethod());
//        channelDO.setPayPlatform(PlatformEnum.PC.getId());
//        channelDO.setUnipayId(unipay.getId());
//        channelDO.setUserId(unipayDO.getUserId());
//
//        //调用渠道域
//        String json = JsonUtils.toStr(channelDO);
//        Map<String, String> map = JsonUtils.convert2Map(json);
//
//        String url = HttpClientUtils.executePostHttpClientUTF( "http://127.0.0.1:8080/pay/channel/ajax/toPay", map );

        //调用的engine
        String json = JsonUtils.toStr(unipayDO);


        Map<String, String> map = JsonUtils.convert2Map(json);


        String url = HttpClientUtils.executePostHttpClientUTF( "http://127.0.0.1:8080/pay/engine/ajax/toPay", map );

        log.info("ret1 = :" + url);

        return (ResponseDO) JsonUtils.convert(url, ResponseDO.class);


    }

    private String validate(PayUnipayDO unipayDO) {
        log.info("开始校验渠道支付参数");
        if (unipayDO == null) {
            return "参数不存在";
        }
        if (unipayDO.getOrderId() <= 0
                || unipayDO.getAmount().compareTo(BigDecimal.ZERO) == -1) {
            return "参数不正确";
        }
        // 支付渠道和支付方式是否存在
        PayChannelEnum payChannel = PayChannelEnum.getById(unipayDO.getPayChannel());
        PayMethodEnum payMethod = PayMethodEnum.getById(unipayDO.getPayMethod());
        if (payChannel == null || payMethod == null) {
            return "支付渠道或者支付方式不存在";
        }
        //增加BeanUtils.

        PayOrder payOrder = payOrderService.loadById(unipayDO.getOrderId());
        //到这一步早在业务层就已经调用PayOrder的createOrder将其状态修改为NotPay了，这里如果不是NotPay,都是错误的
        //还有这里注意对payOrder的归属的校验
        if (payOrder == null || payOrder.getUserId()!=unipayDO.getUserId()||
                payOrder.getStatus() != OrderStatusEnum.NotPay.getId()) {
            return "参数不正确";
        }
        return SUCCESS;

    }


}

package com.xidada.PayCenter.controller.pay;


import com.xidada.PayCenter.controller.BaseController;
import com.xidada.PayCenter.controller.utils.IPUtil;
import com.xidada.PayCenter.intf.DO.PayChannelDO;
import com.xidada.PayCenter.intf.DO.PayUnipayDO;
import com.xidada.PayCenter.intf.DO.ResponseDO;
import com.xidada.PayCenter.intf.entity.Coupon;
import com.xidada.PayCenter.intf.entity.PayEngine;
import com.xidada.PayCenter.intf.enums.*;
import com.xidada.PayCenter.intf.service.pay.PayEngineService;
import com.xidada.PayCenter.intf.service.pay.PayOrderService;
import com.xidada.PayCenter.intf.service.pay.PayStrategy;
import com.xidada.PayCenter.intf.service.pay.PayUnipayService;
import com.xidada.PayCenter.intf.utils.HttpClientUtils;
import com.xidada.PayCenter.intf.utils.JsonUtils;
import com.xidada.PayCenter.service.pay.PayStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/pay/engine")
@Slf4j
public class PayEngineController extends BaseController {

    @Resource
    private PayOrderService payOrderService;
    @Resource
    private PayEngineService payEngineService;




    @PostMapping("/ajax/toPay")
    @ResponseBody
    public ResponseDO pay(PayUnipayDO unipayDO, HttpServletRequest request) throws Exception {
        log.info("to pay engine , engine =:" +  unipayDO );

        // 1 插入主指令
        String userIP = IPUtil.getRequestIP(request);
        PayEngine totalPayEngine = generatePayEngine(unipayDO ,userIP, unipayDO.getAmount(), EngineTypeEnum.TotalCommand, null,  OrderStatusEnum.NotPay, 0);
        payEngineService.insert(totalPayEngine);

        // 2 插入支付要素的子指令，判断金额扣减 到0
        Coupon couponDO = new Coupon();

        return parseSubEngine(unipayDO, userIP, couponDO, totalPayEngine);

    }

    //处理生成所有 子指令
    private ResponseDO parseSubEngine(PayUnipayDO unipayDO, String userIp,
                                      Coupon couponDO, PayEngine totalPayEngine){
        //券：
        ResponseDO responseDO = parseCouponPay(unipayDO, userIp, couponDO, totalPayEngine);
        if(responseDO.isSuccess()){
            return responseDO;
        }


        //余额：


        //如果支付没有完成，需要第三方
        PayEngine thirdPayEngine = generatePayEngine(unipayDO, userIp,unipayDO.getAmount(), EngineTypeEnum.ThirdPartPayCommand,
                EngineStatusEnum.ThirdPartPayStart, OrderStatusEnum.NotPay, totalPayEngine.getId());
        payEngineService.insert(thirdPayEngine);

        //调用 payChannel
        PayChannelDO channelDO = new PayChannelDO();
        channelDO.setAmount(unipayDO.getAmount());
        channelDO.setOrderId(unipayDO.getOrderId());
        channelDO.setPayChannel(unipayDO.getPayChannel());
        channelDO.setPayMethod(unipayDO.getPayMethod());
        channelDO.setUserId(unipayDO.getUserId());
        channelDO.setUnipayId(totalPayEngine.getId());


        String json = JsonUtils.toStr(channelDO);
        Map<String ,String > map = JsonUtils.convert2Map(json);

        String ret1 = HttpClientUtils.executePostHttpClientUTF("http://127.0.0.1:8080/pay/channel/ajax/toPay", map);
        log.info("to pay order , ret =:" + ret1);


        return (ResponseDO) JsonUtils.convert(ret1, ResponseDO.class);
    }


    private ResponseDO parseCouponPay(PayUnipayDO unipayDO, String userIp,
                                      Coupon couponDO, PayEngine totalPayEngine) {
        if(StringUtils.isEmpty(unipayDO.getCouponNum()) || couponDO == null){
            return new ResponseDO(false, "不使用券支付", null);
        }
        couponDO.setStatus(1);
        // couponService.update(couponDO);

        PayEngine couponPayEngine = generatePayEngine(unipayDO, userIp, couponDO.getAmount(),EngineTypeEnum.CouponCommand,
                EngineStatusEnum.CouponUsed,OrderStatusEnum.NotPay,totalPayEngine.getId());
        payEngineService.insert(couponPayEngine);
        //判断券支付金额是否满足
        if(unipayDO.getAmount().compareTo(couponDO.getAmount())<=0){
            unipayDO.setAmount(BigDecimal.ZERO);
            return new ResponseDO(true,SUCCESS, totalPayEngine);
        }else{
            unipayDO.setAmount(unipayDO.getAmount().subtract(couponDO.getAmount()));
        }
        return new ResponseDO(false, "成功使用券支付", null);
    }


    private PayEngine generatePayEngine(PayUnipayDO unipayDO, String userIp,
                                        BigDecimal amount, EngineTypeEnum engineTypeEnum, EngineStatusEnum engineStatusEnum,
                                        OrderStatusEnum orderStatusEnum, int mainEngineId) {
        String desc = orderStatusEnum.getName();
        if(engineStatusEnum!=null){
            desc = String.format(engineStatusEnum.getName(),amount);
        }
        PayEngine payEngine = new PayEngine();
        payEngine.setAmount(amount);
        payEngine.setDesc(desc);
        payEngine.setEngineType(engineTypeEnum.getId());
        payEngine.setMainEngineId(mainEngineId);
        payEngine.setOrderId(unipayDO.getOrderId());
        payEngine.setUnipayId(unipayDO.getUnipayId());
        //具体
        payEngine.setStatus(engineTypeEnum == EngineTypeEnum.CouponCommand? 1:orderStatusEnum.getId());//若使用券，则把券的状态设为已用
        payEngine.setUserId(unipayDO.getUserId());
        payEngine.setUserIp(userIp);
        return payEngine;
    }


}

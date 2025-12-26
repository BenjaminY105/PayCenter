package com.xidada.PayCenter.controller.pay;



import com.xidada.PayCenter.controller.BaseController;
import com.xidada.PayCenter.controller.utils.UserUtils;
import com.xidada.PayCenter.intf.DO.ResponseDO;
import com.xidada.PayCenter.intf.entity.PayOrder;
import com.xidada.PayCenter.intf.entity.VipOrder;
import com.xidada.PayCenter.intf.enums.BizEnum;
import com.xidada.PayCenter.intf.enums.OrderStatusEnum;
import com.xidada.PayCenter.intf.enums.PlatformEnum;
import com.xidada.PayCenter.intf.service.VipOrderService;
import com.xidada.PayCenter.intf.service.pay.PayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.swing.text.Caret;
import java.math.BigDecimal;

@Controller
@RequestMapping("/pay/order")
@Slf4j
public class PayOrderController extends BaseController {

    @Resource
    private PayOrderService payOrderService;



     @PostMapping("/create")
     @ResponseBody
     public ResponseDO payOrder(PayOrder order, HttpServletRequest request)  {
         log.info("to pay  order , order =: "  + order);

         //1 参数校验
         String ret = verifyParams(order);
         if(!StringUtils.equals(ret, SUCCESS)){
             return ResponseDO.fail(ret);
         }

         //2 有没有登录 【pC json接口->json接口】 -》前后端interceptor

         //2 判断是不是老订单同- 》 钱的支付的状态 -》 金额有没有可能 -> 返回的老payorderId
         PayOrder tempOrder = payOrderService.loadByBizIdAndBizOrderId(BizEnum.getById(order.getBizId()), order.getBizOrderId());
         //3 更新金额
         if(tempOrder != null){
             if(tempOrder.getStatus() == OrderStatusEnum.PaySuccess.getId()){
                 return ResponseDO.fail("订单已支付");
             }else {
                 if(tempOrder.getAmount().compareTo(order.getAmount()) !=0){
                     tempOrder.setAmount(order.getAmount());
                     payOrderService.update(tempOrder);
                     return ResponseDO.success(tempOrder.getId());
                 }
             }
         }
         // 3 新订单 就insert 返回id

         payOrderService.insert(order);

         return ResponseDO.success(order.getId());

     }


    /***
     * 页面接口 - SEO
     * @param orderId
     * @param model
     * @param request
     * @return
     * @throws Exception
     */

    @GetMapping("/{orderId}")
    public String toPay(@PathVariable int orderId , Model model, HttpServletRequest request) throws Exception {
        log.info("to pay vip order" );
        if(orderId <=0 ){
            return "redirect:/";
        }

        PayOrder payOrder = payOrderService.loadById(orderId);

        //如果是null，或者是订单状态不是未支付
        return "redirect:/pay/unipay/" + orderId;

    }

    private String verifyParams(PayOrder order){
        if(order == null){
            log.warn("");
            return "订单异常";
        }

        if(BizEnum.getById(order.getBizId()) == null || order.getBizOrderId() <=0){
            return "订单异常";
        }

        if(PlatformEnum.getById(order.getPlatformId()) == null){
            return "访问平台不正确";
        }

        if(StringUtils.isEmpty(order.getCallbackUrl())  || StringUtils.isEmpty(order.getReturnUrl())){
            return "回调参数不能为空";
        }

        return SUCCESS;
    }


}

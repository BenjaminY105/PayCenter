package com.xidada.PayCenter.intf.DO;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
public class PayUnipayDO {
    private int orderId;
    private int unipayId;
    private int userId;
    private int payChannel;
    private int payMethod;
    private BigDecimal amount;
    private String couponNum;
}

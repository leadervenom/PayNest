
package com.paynest.paynest.reinvest.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Policy {

    private Long id;
    private String policyNo;
    private Long customerId;
    private Long productId;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal premium;

    public Policy() {
    }

    public Policy(Long id, String policyNo,
                  Long customerId, Long productId,
                  String status, LocalDate startDate,
                  LocalDate endDate, BigDecimal premium) {

        this.id = id;
        this.policyNo = policyNo;
        this.customerId = customerId;
        this.productId = productId;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.premium = premium;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPolicyNo() {
        return policyNo;
    }

    public void setPolicyNo(String policyNo) {
        this.policyNo = policyNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getPremium() {
        return premium;
    }

    public void setPremium(BigDecimal premium) {
        this.premium = premium;
    }
}


package com.paynest.paynest.reinvest.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Reinvestment {

    private Long id;
    private String refNo;
    private Long userId;
    private Long productId;
    private Long policyId;
    private String type;
    private BigDecimal amount;
    private LocalDateTime createdAt;

    public Reinvestment() {
    }

    public Reinvestment(Long id, String refNo, Long userId,
                        Long productId, Long policyId,
                        String type, BigDecimal amount,
                        LocalDateTime createdAt) {

        this.id = id;
        this.refNo = refNo;
        this.userId = userId;
        this.productId = productId;
        this.policyId = policyId;
        this.type = type;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

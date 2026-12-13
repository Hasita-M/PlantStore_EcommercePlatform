package com.plantstore.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "payment_methods")
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "cardholder_name", nullable = false, length = 200)
    private String cardholderName;

    @Column(name = "card_type", nullable = false, length = 30)
    private String cardType;

    @Column(name = "card_last_four", nullable = false,
            columnDefinition = "CHAR(4)")
    private String cardLastFour;

    @Column(name = "expiry_month", nullable = false)
    private Integer expiryMonth;

    @Column(name = "expiry_year", nullable = false)
    private Integer expiryYear;

    @Column(name = "mock_payment_token", nullable = false,
            unique = true, length = 100)
    private String mockPaymentToken;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    // Default constructor
    public PaymentMethod() {
    }

    // Parameterized constructor
    public PaymentMethod(Customer customer, String cardholderName,
                         String cardType, String cardLastFour,
                         Integer expiryMonth, Integer expiryYear,
                         String mockPaymentToken, Boolean isDefault) {

        this.customer = customer;
        this.cardholderName = cardholderName;
        this.cardType = cardType;
        this.cardLastFour = cardLastFour;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.mockPaymentToken = mockPaymentToken;
        this.isDefault = isDefault;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardLastFour() {
        return cardLastFour;
    }

    public void setCardLastFour(String cardLastFour) {
        this.cardLastFour = cardLastFour;
    }

    public Integer getExpiryMonth() {
        return expiryMonth;
    }

    public void setExpiryMonth(Integer expiryMonth) {
        this.expiryMonth = expiryMonth;
    }

    public Integer getExpiryYear() {
        return expiryYear;
    }

    public void setExpiryYear(Integer expiryYear) {
        this.expiryYear = expiryYear;
    }

    public String getMockPaymentToken() {
        return mockPaymentToken;
    }

    public void setMockPaymentToken(String mockPaymentToken) {
        this.mockPaymentToken = mockPaymentToken;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
}
package com.sanz.duck_app.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "pricing")
public class PricingProperties {

    private BigDecimal quantityDiscountRate;
    private Packaging packaging = new Packaging();
    private CountrySurcharge countrySurcharge = new CountrySurcharge();

    public static class Packaging {
        private BigDecimal woodChargeRate;
        private BigDecimal plasticChargeRate;
        private BigDecimal cardboardDiscountRate;

        public BigDecimal getWoodChargeRate() {
            return woodChargeRate;
        }

        public void setWoodChargeRate(BigDecimal woodChargeRate) {
            this.woodChargeRate = woodChargeRate;
        }

        public BigDecimal getPlasticChargeRate() {
            return plasticChargeRate;
        }

        public void setPlasticChargeRate(BigDecimal plasticChargeRate) {
            this.plasticChargeRate = plasticChargeRate;
        }

        public BigDecimal getCardboardDiscountRate() {
            return cardboardDiscountRate;
        }

        public void setCardboardDiscountRate(BigDecimal cardboardDiscountRate) {
            this.cardboardDiscountRate = cardboardDiscountRate;
        }
    }

    public static class CountrySurcharge {
        private BigDecimal usa;
        private BigDecimal bolivia;
        private BigDecimal india;
        private BigDecimal defaultRate;

        public BigDecimal getUsa() {
            return usa;
        }

        public void setUsa(BigDecimal usa) {
            this.usa = usa;
        }

        public BigDecimal getBolivia() {
            return bolivia;
        }

        public void setBolivia(BigDecimal bolivia) {
            this.bolivia = bolivia;
        }

        public BigDecimal getIndia() {
            return india;
        }

        public void setIndia(BigDecimal india) {
            this.india = india;
        }

        public BigDecimal getDefaultRate() {
            return defaultRate;
        }

        public void setDefaultRate(BigDecimal defaultRate) {
            this.defaultRate = defaultRate;
        }
    }

    public BigDecimal getQuantityDiscountRate() {
        return quantityDiscountRate;
    }

    public void setQuantityDiscountRate(BigDecimal quantityDiscountRate) {
        this.quantityDiscountRate = quantityDiscountRate;
    }

    public Packaging getPackaging() {
        return packaging;
    }

    public void setPackaging(Packaging packaging) {
        this.packaging = packaging;
    }

    public CountrySurcharge getCountrySurcharge() {
        return countrySurcharge;
    }

    public void setCountrySurcharge(CountrySurcharge countrySurcharge) {
        this.countrySurcharge = countrySurcharge;
    }
}

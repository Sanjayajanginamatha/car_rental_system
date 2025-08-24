package com.example.car_rental_system.dto;



public class CarDto {


    public class CarDTO {
        private Long id;
        private String brand;
        private String model;
        private double pricePerDay;

        public CarDTO() {}

        public CarDTO(Long id, String brand, String model, double pricePerDay) {
            this.id = id;
            this.brand = brand;
            this.model = model;
            this.pricePerDay = pricePerDay;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }

        public double getPricePerDay() { return pricePerDay; }
        public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }
    }


}
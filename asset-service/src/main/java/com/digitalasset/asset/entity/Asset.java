package com.digitalasset.asset.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="assets")
public class Asset {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=120) @Column(nullable=false) private String name;
    @Size(max=1000) private String description;
    @NotBlank @Size(max=60) @Column(nullable=false) private String assetType;
    @NotBlank @Size(max=100) @Column(nullable=false) private String owner;
    @Size(max=60) private String licenseType;
    @NotNull @PositiveOrZero private Double price;
    @NotBlank @Size(max=30) private String status;
    public Asset() {}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getAssetType(){return assetType;} public void setAssetType(String v){assetType=v;}
    public String getOwner(){return owner;} public void setOwner(String v){owner=v;}
    public String getLicenseType(){return licenseType;} public void setLicenseType(String v){licenseType=v;}
    public Double getPrice(){return price;} public void setPrice(Double v){price=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}

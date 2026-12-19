package com.tatastrive.shoppingcart.model;

import jakarta.persistence.*;

@Entity
public class Image {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String fileName;
    private String fileType;
    private String url;

    @Lob
    private byte[] image;
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    public byte[] getImage() { return image; }
    public void setImage(byte[] data) { image = data; }
    public Product getProduct() { return product; }
    public void setProduct(Product value) { product = value; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}

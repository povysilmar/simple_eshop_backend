package cz.cvut.fit.tjv_semestral.controller.dto;

import java.util.List;

public class OrderDTO {
    public Long id;
    public int sum;
    public String status;
    public List<ProductDTO> products;
}

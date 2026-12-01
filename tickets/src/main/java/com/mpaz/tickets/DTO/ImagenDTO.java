package com.mpaz.tickets.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImagenDTO {

    private Integer imagen_id;

    private String imagen_url;

    private Integer ticket_id;
}

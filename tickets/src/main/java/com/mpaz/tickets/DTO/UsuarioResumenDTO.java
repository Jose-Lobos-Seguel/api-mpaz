package com.mpaz.tickets.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioResumenDTO {
    
    private Integer usuario_id;
    private String usuario_nombre;
    private String usuario_correo;
    private Integer rol_Id;
}
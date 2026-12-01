package com.mpaz.users.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioDTO {

    private Integer usuario_id;

    private String usuario_nombre;

    private String usuario_correo;

    private String usuario_password;

    private Integer rol_Id;
}

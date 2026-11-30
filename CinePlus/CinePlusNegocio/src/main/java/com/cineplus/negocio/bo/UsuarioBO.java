package com.cineplus.negocio.bo;

import com.cineplus.dto.ActualizarPerfilDTO;
import com.cineplus.dto.CredencialesDTO;
import com.cineplus.dto.RegistroUsuarioDTO;
import com.cineplus.dto.ResultadoDTO;
import com.cineplus.dto.RolDTO;
import com.cineplus.dto.UsuarioDTO;
import com.cineplus.entidades.Usuario;
import com.cineplus.entidades.enums.Rol;
import com.cineplus.negocio.seguridad.HashContrasena;
import com.cineplus.persistencia.uow.UnitOfWork;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del usuario: registro, inicio de sesion, consulta y perfil.
 *
 * @author Luis Guillermo Franco Murrieta
 */
public class UsuarioBO {

    private final HashContrasena hash = new HashContrasena();

    public ResultadoDTO<UsuarioDTO> registrar(RegistroUsuarioDTO datos) throws Exception {
        List<String> errores = Validaciones.registro(datos);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }
        ResultadoDTO<String> correo = Validaciones.correo(datos.correo());
        if (!correo.exitoso()) {
            return ResultadoDTO.error(correo.mensaje());
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre().strip());
        usuario.setNombreUsuario(Validaciones.textoOpcional(datos.nombreUsuario()));
        usuario.setCorreo(correo.dato());
        usuario.setTelefono(Validaciones.textoOpcional(datos.telefono()));
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        usuario.setRol(Rol.CLIENTE);
        usuario.setContrasena(hash.crear(datos.contrasena()));

        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();
            if (uow.usuarioDAO().buscarPorCorreo(usuario.getCorreo()).isPresent()) {
                return ResultadoDTO.error("Ese correo ya tiene una cuenta. Inicia sesión para continuar.");
            }
            uow.usuarioDAO().insertar(usuario);
            uow.commit();
            return ResultadoDTO.ok(aDTO(usuario));
        }
    }

    public ResultadoDTO<UsuarioDTO> autenticar(CredencialesDTO datos) throws Exception {
        if (datos == null) {
            return ResultadoDTO.error("Captura tu correo y contraseña.");
        }
        ResultadoDTO<String> correo = Validaciones.correo(datos.correo());
        if (!correo.exitoso()) {
            return ResultadoDTO.error(correo.mensaje());
        }
        if (datos.contrasena() == null || datos.contrasena().length == 0
                || datos.contrasena().length > 72) {
            return ResultadoDTO.error("Captura tu contraseña.");
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            Optional<Usuario> encontrado = uow.usuarioDAO().buscarPorCorreo(correo.dato());
            if (encontrado.isEmpty()
                    || !hash.coincide(datos.contrasena(), encontrado.get().getContrasena())) {
                return ResultadoDTO.error("Correo o contraseña incorrectos.");
            }
            return ResultadoDTO.ok(aDTO(encontrado.get()));
        }
    }

    /**
     * Lee el usuario de la BD (puntos al dia) y lo devuelve como DTO, sin contrasena.
     */
    public ResultadoDTO<UsuarioDTO> obtener(Integer idUsuario) throws Exception {
        if (idUsuario == null) {
            return ResultadoDTO.error("No se encontró el usuario.");
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            Optional<Usuario> usuario = uow.usuarioDAO().buscarPorId(idUsuario);
            if (usuario.isEmpty()) {
                return ResultadoDTO.error("No se encontró el usuario.");
            }
            return ResultadoDTO.ok(aDTO(usuario.get()));
        }
    }

    /**
     * Actualiza nombre, nombre de usuario y telefono. Si viene una contrasena
     * nueva, la guarda con BCrypt. Correo, rol y puntos no se modifican aqui.
     */
    public ResultadoDTO<UsuarioDTO> actualizarPerfil(Integer idUsuario, ActualizarPerfilDTO datos) throws Exception {
        List<String> errores = ValidacionesCuenta.perfil(datos);
        if (!errores.isEmpty()) {
            return ResultadoDTO.errores(errores);
        }
        if (idUsuario == null) {
            return ResultadoDTO.error("No se encontró el usuario.");
        }
        try (UnitOfWork uow = new UnitOfWork()) {
            uow.iniciar();
            Optional<Usuario> optUsuario = uow.usuarioDAO().buscarPorId(idUsuario);
            if (optUsuario.isEmpty()) {
                return ResultadoDTO.error("No se encontró el usuario.");
            }
            Usuario usuario = optUsuario.get();

            usuario.setNombre(datos.nombre().strip());
            usuario.setNombreUsuario(Validaciones.textoOpcional(datos.nombreUsuario()));
            usuario.setTelefono(Validaciones.textoOpcional(datos.telefono()));
            if (ValidacionesCuenta.cambiaContrasena(datos)) {
                usuario.setContrasena(hash.crear(datos.nuevaContrasena().toCharArray()));
            }

            Usuario actualizado = uow.usuarioDAO().actualizar(usuario);
            uow.commit();
            return ResultadoDTO.ok(aDTO(actualizado));
        }
    }

    static UsuarioDTO aDTO(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getNombreUsuario(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getFechaNacimiento(),
                usuario.getPuntosAcumulados(),
                RolDTO.valueOf(usuario.getRol().name()));
    }
}

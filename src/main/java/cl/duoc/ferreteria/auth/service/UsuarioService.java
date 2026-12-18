package cl.duoc.ferreteria.auth.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.duoc.ferreteria.auth.dto.UsuarioRequest;
import cl.duoc.ferreteria.auth.exception.ConflictoException;
import cl.duoc.ferreteria.auth.exception.RecursoNoEncontradoException;
import cl.duoc.ferreteria.auth.model.Usuario;
import cl.duoc.ferreteria.auth.repository.UsuarioRepository;
import cl.duoc.ferreteria.auth.util.RutValidador;

// CRUD de usuarios (solo ADMINISTRADOR, ver SecurityConfig). Movido desde el backend de la tienda
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private PasswordEncoder encoder;

    public List<Usuario> listar() {
        return repository.findAll();
    }

    public Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    public Usuario guardar(UsuarioRequest datos) {
        RutValidador.validar(datos.getRut());
        String correo = datos.getCorreo().trim().toLowerCase();
        if (repository.existsByCorreo(correo)) {
            throw new ConflictoException("Ya existe un usuario con ese correo: " + correo);
        }
        if (estaVacia(datos.getClave())) {
            throw new IllegalArgumentException("clave: no debe estar vacío");
        }
        Usuario usuario = new Usuario();
        copiarDatos(datos, usuario, correo);
        usuario.setClave(encoder.encode(datos.getClave()));
        return repository.save(usuario);
    }

    public Usuario actualizar(Long id, UsuarioRequest datos) {
        Usuario actual = buscar(id);
        RutValidador.validar(datos.getRut());
        String correo = datos.getCorreo().trim().toLowerCase();
        if (repository.existsByCorreoAndIdNot(correo, id)) {
            throw new ConflictoException("Ya existe un usuario con ese correo: " + correo);
        }
        copiarDatos(datos, actual, correo);
        // Clave opcional: vacía conserva la actual; con valor se reemplaza (cifrada)
        if (!estaVacia(datos.getClave())) {
            actual.setClave(encoder.encode(datos.getClave()));
        }
        return repository.save(actual);
    }

    // Las boletas viven en otra base: si el usuario tenía compras, conservan su usuario_id y los
    // datos de contacto, pero Auth no puede revisarlo (bases separadas, decisión del equipo)
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private void copiarDatos(UsuarioRequest datos, Usuario usuario, String correo) {
        usuario.setNombre(datos.getNombre());
        usuario.setRut(datos.getRut());
        usuario.setCorreo(correo);
        usuario.setTelefono(datos.getTelefono());
        usuario.setRol(datos.getRol());
        usuario.setTipoCliente(datos.getTipoCliente());
        usuario.setCuentaCorriente(datos.getCuentaCorriente());
        usuario.setApellidos(datos.getApellidos());
        usuario.setFechaNacimiento(datos.getFechaNacimiento());
        usuario.setRegion(datos.getRegion());
        usuario.setComuna(datos.getComuna());
        usuario.setDireccion(datos.getDireccion());
    }

    private boolean estaVacia(String texto) {
        return texto == null || texto.isBlank();
    }
}

package Servicio;

import Modelo.Usuario;
import Persistencia.UsuarioDao;
import com.google.gson.JsonObject;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;

public class UsuarioServicio {

    private UsuarioDao ud;

    public UsuarioServicio() {
        ud = new UsuarioDao();
    }

    /**
     * Registra un nuevo usuario en el sistema
     * @param json Objeto JSON con los datos del usuario
     * @return JsonObject con el resultado de la operación
     */
    public JsonObject registrar(JsonObject json) {
        JsonObject response = new JsonObject();
        
        try {
            // Obtener campos del JSON - CORREGIDO: usar los nombres correctos
            String name = obtenerCampo(json, "nombre");
            String email = obtenerCampo(json, "correo");
            String password = obtenerCampo(json, "contraseña");
            String birthdate = obtenerCampo(json, "fechanacimiento");

            // Validar formato de fecha (opcional pero recomendado)
            LocalDate fechanacimiento = null;
            if (birthdate != null && !birthdate.trim().isEmpty()) {
                try {
                    fechanacimiento = LocalDate.parse(birthdate);
                } catch (Exception e) {
                    response.addProperty("success", false);
                    response.addProperty("mensaje", "Formato de fecha inválido. Use yyyy-MM-dd");
                    return response;
                }
            }

            // Llamar al método de registro
            String resultado = registrarUsuario(name, email, password, birthdate);

            // Construir respuesta
            response.addProperty("success", resultado.equals("Usuario registrado exitosamente"));
            response.addProperty("mensaje", resultado);

        } catch (Exception e) {
            System.out.println("[SERVICIO-ERROR] " + e.getMessage());
            e.printStackTrace();
            response.addProperty("success", false);
            response.addProperty("mensaje", "Error inesperado: " + e.getMessage());
        }

        return response;
    }

    /**
     * Valida las credenciales de login
     * @param json Objeto JSON con correo y contraseña
     * @return JsonObject con el resultado del login
     */
    public JsonObject login(JsonObject json) {
        JsonObject response = new JsonObject();

        String correo = obtenerCampo(json, "correo");
        String contraseña = obtenerCampo(json, "contraseña");

        String[] resultado = validarLogin(correo, contraseña);

        response.addProperty("success", resultado[0].equals("success"));
        response.addProperty("mensaje", resultado[1]);

        // Si el login es exitoso, devolver el correo
        if (resultado[0].equals("success") && resultado.length > 2) {
            response.addProperty("correo", resultado[2]);
        }

        return response;
    }

    /**
     * Obtiene el perfil completo de un usuario
     * @param correo Email del usuario
     * @return JsonObject con los datos del usuario
     */
    public JsonObject obtenerPerfil(String correo) {
        JsonObject response = new JsonObject();

        if (correo == null || correo.trim().isEmpty()) {
            response.addProperty("success", false);
            response.addProperty("mensaje", "Correo no proporcionado");
            return response;
        }

        Object[] resultado = obtenerPerfilUsuario(correo);

        response.addProperty("success", resultado[0].equals("success"));
        response.addProperty("mensaje", (String) resultado[1]);

        if (resultado[0].equals("success") && resultado.length > 2) {
            Usuario usuario = (Usuario) resultado[2];

            // Crear objeto JSON con los datos del usuario
            JsonObject usuarioJson = new JsonObject();
            usuarioJson.addProperty("idusuario", usuario.getId());
            usuarioJson.addProperty("nombre", usuario.getName());
            usuarioJson.addProperty("correo", usuario.getEmail());

            if (usuario.getBirthDate() != null) {
                usuarioJson.addProperty("fechanacimiento", usuario.getBirthDate());
            }

            response.add("usuario", usuarioJson);
        }

        return response;
    }

    /**
     * Registra un nuevo usuario en la base de datos
     * @param name Nombre del usuario
     * @param email Email del usuario
     * @param password Contraseña del usuario
     * @param birthDate Fecha de nacimiento (formato yyyy-MM-dd)
     * @return Mensaje indicando el resultado de la operación
     */
    public String registrarUsuario(String name, String email, String password, String birthDate) {
        try {
            System.out.println("[SERVICIO] Iniciando registro de usuario: " + email);

            // Validaciones básicas
            if (name == null || name.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
                return "Todos los campos son obligatorios";
            }

            if (!email.contains("@")) {
                return "El formato del correo no es válido";
            }

            if (password.length() < 6) {
                return "La contraseña debe tener al menos 6 caracteres";
            }

            // Crear objeto Usuario
            Usuario usuario = new Usuario(0, name, email, password, birthDate);

            // Guardar en base de datos
            ud.saveUsuario(usuario);

            System.out.println("[SERVICIO] Usuario registrado exitosamente");
            return "Usuario registrado exitosamente";

        } catch (SQLException e) {
            System.out.println("[SERVICIO-ERROR] " + e.getMessage());
            e.printStackTrace();
            
            if (e.getMessage().contains("duplicate key") || 
                e.getMessage().contains("ya existe") ||
                e.getMessage().contains("unique constraint")) {
                return "El correo ya está registrado";
            }
            
            return "Error al registrar el usuario: " + e.getMessage();
        } catch (Exception e) {
            System.out.println("[SERVICIO-ERROR] " + e.getMessage());
            e.printStackTrace();
            return "Error inesperado al registrar el usuario";
        }
    }

    /**
     * Valida las credenciales de login de un usuario
     * @param email Email del usuario
     * @param password Contraseña del usuario
     * @return Array con [estado, mensaje, correo]
     */
    public String[] validarLogin(String email, String password) {
        System.out.println("[SERVICIO] Validando login para: " + email);

        // Validaciones básicas
        if (email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return new String[]{"error", "Por favor ingrese correo y contraseña"};
        }

        // Verificar credenciales en la base de datos
        boolean valido = ud.verificarLogin(email, password);

        if (valido) {
            System.out.println("[SERVICIO] Login exitoso para: " + email);
            return new String[]{"success", "Login exitoso", email};
        } else {
            System.out.println("[SERVICIO] Login fallido para: " + email);
            return new String[]{"error", "Correo o contraseña incorrectos"};
        }
    }

    /**
     * Obtiene los datos completos de un usuario por su correo
     * @param correo Email del usuario
     * @return Array con [estado, mensaje, usuario]
     */
    public Object[] obtenerPerfilUsuario(String correo) {
        try {
            System.out.println("[SERVICIO] Obteniendo perfil para: " + correo);

            if (correo == null || correo.trim().isEmpty()) {
                return new Object[]{"error", "Correo no proporcionado"};
            }

            Usuario usuario = ud.buscarUsuarioPorCorreo(correo);

            if (usuario != null) {
                System.out.println("[SERVICIO] Usuario encontrado: " + usuario.getName());
                return new Object[]{"success", "Usuario encontrado", usuario};
            } else {
                System.out.println("[SERVICIO] Usuario no encontrado: " + correo);
                return new Object[]{"error", "Usuario no encontrado"};
            }

        } catch (Exception e) {
            System.out.println("[SERVICIO-ERROR] " + e.getMessage());
            e.printStackTrace();
            return new Object[]{"error", "Error al obtener el perfil"};
        }
    }

    /**
     * Actualiza los datos de un usuario existente
     * @param correoOriginal Correo actual del usuario
     * @param nuevoCorreo Nuevo correo (puede ser el mismo)
     * @param telefono Nuevo teléfono (no usado actualmente)
     * @param contraseña Nueva contraseña
     * @return Mensaje indicando el resultado de la operación
     */
    public String actualizarUsuario(String correoOriginal, String nuevoCorreo,
                                    String telefono, String contraseña) {
        try {
            System.out.println("[SERVICIO] Actualizando usuario: " + correoOriginal);

            if (correoOriginal == null || correoOriginal.trim().isEmpty()) {
                return "Correo original no proporcionado";
            }

            // Verificar si hay cambios para actualizar
            boolean sinCambios = (nuevoCorreo == null || nuevoCorreo.trim().isEmpty() || nuevoCorreo.equals(correoOriginal))
                    && (telefono == null || telefono.trim().isEmpty())
                    && (contraseña == null || contraseña.trim().isEmpty());

            if (sinCambios) {
                return "No hay cambios para actualizar";
            }

            // Buscar usuario actual
            Usuario usuario = ud.buscarUsuarioPorCorreo(correoOriginal);

            if (usuario == null) {
                return "Usuario no encontrado";
            }

            // Actualizar correo si es diferente
            if (nuevoCorreo != null && !nuevoCorreo.trim().isEmpty() && !nuevoCorreo.equals(correoOriginal)) {
                Usuario usuarioConNuevoCorreo = ud.buscarUsuarioPorCorreo(nuevoCorreo);
                if (usuarioConNuevoCorreo != null) {
                    return "El nuevo correo ya está en uso";
                }
                usuario.setEmail(nuevoCorreo);
            }

            // Actualizar contraseña
            if (contraseña != null && !contraseña.trim().isEmpty()) {
                usuario.setPasseword(contraseña);
            }

            // Guardar cambios
            ud.editarUsuario(usuario, correoOriginal);

            System.out.println("[SERVICIO] Usuario actualizado exitosamente");
            return "Perfil actualizado correctamente";

        } catch (SQLException e) {
            System.out.println("[SERVICIO-ERROR] " + e.getMessage());
            e.printStackTrace();
            
            if (e.getMessage().contains("duplicate key")) {
                return "El correo ya está en uso";
            }
            
            return "Error al actualizar el perfil: " + e.getMessage();
        } catch (Exception e) {
            System.out.println("[SERVICIO-ERROR] " + e.getMessage());
            e.printStackTrace();
            return "Error inesperado al actualizar el perfil";
        }
    }

    /**
     * Método auxiliar para obtener un campo del JSON
     * @param json Objeto JSON
     * @param campo Nombre del campo a obtener
     * @return Valor del campo como String, o null si no existe
     */
    private String obtenerCampo(JsonObject json, String campo) {
        return json.has(campo) ? json.get(campo).getAsString() : null;
    }
}
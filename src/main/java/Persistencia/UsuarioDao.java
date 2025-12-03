package Persistencia;

import Modelo.Usuario;
import Persistencia.datos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

/**
 *
 * @author esteb
 */
public class UsuarioDao {

    static final String URL = "jdbc:postgresql://localhost:5432/ProyectoMB";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456789";

    /**
     * Guarda un nuevo usuario en la base de datos
     * @param usuario Objeto Usuario con los datos a guardar
     * @throws SQLException Si hay un error en la base de datos
     */
    public void saveUsuario(Usuario usuario) throws SQLException {
        System.out.println("[DEBUG] UsuarioDao.saveUsuario - Iniciando registro de usuario");
        System.out.println("[DEBUG] Datos del usuario - Nombre: " + usuario.getName() + ", Correo: " + usuario.getEmail());

        // SQL con solo los campos esenciales
        String sql = "INSERT INTO Usuario(nombre, correo, contraseña, fechanacimiento) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("[DEBUG] Driver PostgreSQL cargado correctamente");

            datos conbd = new datos(URL, USER, PASSWORD);
            conn = conbd.getConn();

            if (conn == null) {
                throw new SQLException("No se pudo establecer conexión a la base de datos");
            }

            System.out.println("[DEBUG] Conexión establecida, preparando statement");

            stmt = conn.prepareStatement(sql);
            
            // Setear todos los parámetros en el orden correcto
            stmt.setString(1, usuario.getName());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getPasseword());
            
            // Validar y setear la fecha de nacimiento
            if (usuario.getBirthDate() != null && !usuario.getBirthDate().trim().isEmpty()) {
                try {
                    stmt.setDate(4, java.sql.Date.valueOf(usuario.getBirthDate()));
                    System.out.println("[DEBUG] Fecha de nacimiento: " + usuario.getBirthDate());
                } catch (IllegalArgumentException e) {
                    System.out.println("[ERROR] Formato de fecha inválido: " + usuario.getBirthDate());
                    throw new SQLException("Formato de fecha inválido. Use yyyy-MM-dd", e);
                }
            } else {
                stmt.setNull(4, java.sql.Types.DATE);
                System.out.println("[DEBUG] Fecha de nacimiento: NULL");
            }

            System.out.println("[DEBUG] Ejecutando INSERT en la base de datos");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[DEBUG] Usuario guardado exitosamente. Filas afectadas: " + rowsAffected);

        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Driver PostgreSQL no encontrado: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Driver PostgreSQL no encontrado", e);
        } catch (SQLException e) {
            System.out.println("[ERROR] Error SQL al guardar usuario: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } catch (Exception e) {
            System.out.println("[ERROR] Error general al guardar usuario: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Error al guardar usuario", e);
        } finally {
            try {
                if (stmt != null) {
                    stmt.close();
                }
                if (conn != null) {
                    conn.close();
                }
                System.out.println("[DEBUG] Conexión cerrada correctamente");
            } catch (SQLException e) {
                System.out.println("[ERROR] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Verifica las credenciales de login de un usuario
     * @param correo Email del usuario
     * @param contraseña Contraseña del usuario
     * @return true si las credenciales son correctas, false en caso contrario
     */
    public boolean verificarLogin(String correo, String contraseña) {
        String sql = "SELECT * FROM usuario WHERE correo = ? AND contraseña = ?";
        boolean existe = false;

        System.out.println("[DEBUG] Intentando login con correo: " + correo);

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("[DEBUG] Driver PostgreSQL cargado correctamente");

            datos conbd = new datos(URL, USER, PASSWORD);
            conn = conbd.getConn();

            if (conn != null) {
                System.out.println("[DEBUG] Conexión a base de datos establecida");
            } else {
                System.out.println("[ERROR] No se pudo establecer conexión a la base de datos");
                return false;
            }

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, correo);
            stmt.setString(2, contraseña);

            System.out.println("[DEBUG] Ejecutando query de login");

            rs = stmt.executeQuery();

            if (rs.next()) {
                existe = true;
                System.out.println("[DEBUG] Usuario encontrado - Login exitoso");
            } else {
                System.out.println("[DEBUG] Usuario NO encontrado - Credenciales inválidas");
            }

        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Driver PostgreSQL no encontrado: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("[ERROR] Error SQL al validar login: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("[ERROR] Error general al validar login: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
                System.out.println("[DEBUG] Conexión cerrada correctamente");
            } catch (SQLException e) {
                System.out.println("[ERROR] Error al cerrar recursos: " + e.getMessage());
            }
        }

        System.out.println("[DEBUG] Resultado de verificación: " + existe);
        return existe;
    }

    /**
     * Busca un usuario por su correo electrónico
     * @param correo Email del usuario a buscar
     * @return Objeto Usuario si se encuentra, null en caso contrario
     * @throws SQLException Si hay un error en la base de datos
     */
    public Usuario buscarUsuarioPorCorreo(String correo) throws SQLException {
        String sql = "SELECT idusuario, nombre, correo, contraseña, telefono, rol, cedula, fechanacimiento "
                + "FROM usuario WHERE correo = ?";

        System.out.println("[DEBUG] UsuarioDao.buscarUsuarioPorCorreo - Buscando: " + correo);

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Usuario usuario = null;

        try {
            Class.forName("org.postgresql.Driver");

            datos conbd = new datos(URL, USER, PASSWORD);
            conn = conbd.getConn();

            if (conn == null) {
                throw new SQLException("No se pudo establecer conexión");
            }

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, correo);

            rs = stmt.executeQuery();

            if (rs.next()) {
                // Obtener la fecha de nacimiento
                java.sql.Date fechaBd = rs.getDate("fechanacimiento");
                String fechaStr = null;
                if (fechaBd != null) {
                    fechaStr = fechaBd.toString(); // Formato yyyy-MM-dd
                }

                // Crear el usuario con los datos de la base de datos
                usuario = new Usuario(
                        rs.getInt("idusuario"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("contraseña"),
                        fechaStr
                );

                System.out.println("[DEBUG] Usuario encontrado: " + usuario.getName());
                System.out.println("[DEBUG] ID: " + usuario.getId());
                System.out.println("[DEBUG] Fecha de nacimiento: " + fechaStr);
            } else {
                System.out.println("[DEBUG] No se encontró usuario con correo: " + correo);
            }

        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Driver PostgreSQL no encontrado: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Driver PostgreSQL no encontrado", e);
        } catch (SQLException e) {
            System.out.println("[ERROR] Error SQL: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
                System.out.println("[DEBUG] Recursos cerrados correctamente");
            } catch (SQLException e) {
                System.out.println("[ERROR] Error cerrando recursos: " + e.getMessage());
            }
        }

        return usuario;
    }

    /**
     * Actualiza los datos de un usuario existente
     * @param usuario Objeto Usuario con los nuevos datos
     * @param correoOriginal Correo actual del usuario (para identificarlo)
     * @throws SQLException Si hay un error en la base de datos
     */
    public void editarUsuario(Usuario usuario, String correoOriginal) throws SQLException {
        String sql = "UPDATE usuario SET correo = ?, contraseña = ? WHERE correo = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            Class.forName("org.postgresql.Driver");

            datos conbd = new datos(URL, USER, PASSWORD);
            conn = conbd.getConn();

            if (conn == null) {
                throw new SQLException("No se pudo establecer conexión a la base de datos");
            }

            stmt = conn.prepareStatement(sql);
            
            // Orden correcto de parámetros
            stmt.setString(1, usuario.getEmail());      // nuevo correo
            stmt.setString(2, usuario.getPasseword());   // nueva contraseña
            stmt.setString(3, correoOriginal);          // correo actual (WHERE)

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Actualización falló, ninguna fila afectada. Usuario no encontrado.");
            }

            System.out.println("[DEBUG] Usuario actualizado exitosamente");
            System.out.println("[DEBUG] Correo original: " + correoOriginal);
            System.out.println("[DEBUG] Nuevo correo: " + usuario.getEmail());

        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Driver PostgreSQL no encontrado: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Driver PostgreSQL no encontrado", e);
        } catch (SQLException e) {
            System.out.println("[ERROR] Error SQL al actualizar usuario: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
                System.out.println("[DEBUG] Conexión cerrada correctamente");
            } catch (SQLException e) {
                System.out.println("[ERROR] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Elimina un usuario de la base de datos
     * @param correo Email del usuario a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     * @throws SQLException Si hay un error en la base de datos
     */
    public boolean eliminarUsuario(String correo) throws SQLException {
        String sql = "DELETE FROM usuario WHERE correo = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        boolean eliminado = false;

        try {
            Class.forName("org.postgresql.Driver");

            datos conbd = new datos(URL, USER, PASSWORD);
            conn = conbd.getConn();

            if (conn == null) {
                throw new SQLException("No se pudo establecer conexión a la base de datos");
            }

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, correo);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                eliminado = true;
                System.out.println("[DEBUG] Usuario eliminado: " + correo);
            } else {
                System.out.println("[DEBUG] No se encontró usuario con correo: " + correo);
            }

        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] Driver PostgreSQL no encontrado: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Driver PostgreSQL no encontrado", e);
        } catch (SQLException e) {
            System.out.println("[ERROR] Error SQL al eliminar usuario: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("[ERROR] Error al cerrar conexión: " + e.getMessage());
            }
        }

        return eliminado;
    }
}
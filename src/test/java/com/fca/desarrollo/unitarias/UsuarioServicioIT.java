package com.fca.desarrollo.unitarias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DatabaseTestCase;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.DatabaseConnection;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.CachedDataSet;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.SortedTable;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fca.desarrollo.unitarias.unitcrud.dao.ConexionBD;
import com.fca.desarrollo.unitarias.unitcrud.dao.UsuarioDAO;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;
import com.fca.desarrollo.unitarias.unitcrud.servicio.UsuarioServicio;

public class UsuarioServicioIT extends DatabaseTestCase {

    private static final String ESQUEMA_BD = "pruebas_unitarias";
    private static final String TABLA_USUARIOS = "usuarios";

    private static IDataSet respaldoDatosReales;

    private UsuarioServicio usuarioServicio;

    @BeforeAll
    static void respaldarDatosReales() throws Exception {
        IDatabaseConnection conexion = crearConexionDbUnit();
        try {
            configurarConexionMySql(conexion.getConfig());
            respaldoDatosReales = new CachedDataSet(
                    conexion.createDataSet(new String[] { TABLA_USUARIOS }));
        } finally {
            conexion.close();
        }
    }

    @AfterAll
    static void restaurarDatosReales() throws Exception {
        if (respaldoDatosReales == null) {
            return;
        }
        IDatabaseConnection conexion = crearConexionDbUnit();
        try {
            configurarConexionMySql(conexion.getConfig());
            if (respaldoDatosReales.getTable(TABLA_USUARIOS).getRowCount() == 0) {
                DatabaseOperation.DELETE_ALL.execute(conexion, respaldoDatosReales);
            } else {
                DatabaseOperation.CLEAN_INSERT.execute(conexion, respaldoDatosReales);
            }
        } finally {
            conexion.close();
        }
    }

    @Override
    @BeforeEach
    protected void setUp() throws Exception {
        super.setUp();
        usuarioServicio = new UsuarioServicio(new UsuarioDAO());
    }

    @Override
    @AfterEach
    protected void tearDown() throws Exception {
        super.tearDown();
    }

    @Override
    protected IDatabaseConnection getConnection() throws Exception {
        return crearConexionDbUnit();
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        configurarConexionMySql(config);
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        return cargarDataSet("/datasets/usuarios-inicial.xml");
    }

    @Override
    protected DatabaseOperation getSetUpOperation() throws Exception {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() throws Exception {
        return DatabaseOperation.NONE;
    }

    @Test
    public void debeRegistrarUsuarioCorrectamente() throws Exception {
        Usuario registrado = usuarioServicio.registrarUsuario(
                "Carlos Perez",
                "carlos@correo.com",
                "Password789");

        assertNotNull(registrado);
        assertTrue(registrado.getId() > 0, "El ID generado debe ser mayor a cero");
        assertEquals("Carlos Perez", registrado.getNombre());
        assertEquals("carlos@correo.com", registrado.getEmail());
        assertEquals("Password789", registrado.getPassword());

        Usuario consultado = usuarioServicio.consultarUsuario(registrado.getId());
        assertNotNull(consultado);
        assertEquals(registrado.getId(), consultado.getId());
        assertEquals("Carlos Perez", consultado.getNombre());
        assertEquals("carlos@correo.com", consultado.getEmail());

        ITable tablaEsperada = cargarDataSet("/datasets/usuarios-esperado-registro.xml")
                .getTable(TABLA_USUARIOS);
        ITable tablaActual = obtenerTablaUsuariosOrdenada();

        Assertion.assertEqualsIgnoreCols(tablaEsperada, tablaActual, new String[] { "id" });
    }

    @Test
    public void debeConsultarUsuarioExistente() {
        Usuario encontrado = usuarioServicio.consultarUsuario(1);

        assertNotNull(encontrado);
        assertEquals(1, encontrado.getId());
        assertEquals("Ana Lopez", encontrado.getNombre());
        assertEquals("ana@correo.com", encontrado.getEmail());
        assertEquals("Password123", encontrado.getPassword());

        List<Usuario> usuarios = usuarioServicio.obtenerUsuarios();
        assertEquals(2, usuarios.size());
    }

    @Test
    public void debeActualizarUsuarioExistente() throws Exception {
        Usuario usuarioModificado = new Usuario(
                "Ana Actualizada",
                "ana.actualizada@correo.com",
                "NuevaPassword1");
        usuarioModificado.setId(1);

        Usuario actualizado = usuarioServicio.modificarUsuario(usuarioModificado);

        assertNotNull(actualizado);
        assertEquals(1, actualizado.getId());
        assertEquals("Ana Actualizada", actualizado.getNombre());
        assertEquals("ana.actualizada@correo.com", actualizado.getEmail());
        assertEquals("NuevaPassword1", actualizado.getPassword());

        ITable tablaEsperada = cargarDataSet("/datasets/usuarios-esperado-actualizacion.xml")
                .getTable(TABLA_USUARIOS);
        ITable tablaActual = obtenerTablaUsuariosOrdenada();

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    @Test
    public void debeLanzarExcepcionAlActualizarUsuarioInexistente() throws Exception {
        Usuario usuarioInexistente = new Usuario(
                "Usuario Inexistente",
                "inexistente@correo.com",
                "Password999");
        usuarioInexistente.setId(999);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioServicio.modificarUsuario(usuarioInexistente));

        assertEquals("El usuario no existe", excepcion.getMessage());

        ITable tablaEsperada = getDataSet().getTable(TABLA_USUARIOS);
        ITable tablaActual = obtenerTablaUsuariosOrdenada();

        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    @Test
    public void debeEliminarUsuarioExistente() throws Exception {
        ITable tablaAntesEsperada = cargarDataSet("/datasets/usuarios-inicial.xml")
                .getTable(TABLA_USUARIOS);
        Assertion.assertEquals(tablaAntesEsperada, obtenerTablaUsuariosOrdenada());

        boolean eliminado = usuarioServicio.eliminarUsuario(2);

        assertTrue(eliminado);
        assertNull(usuarioServicio.consultarUsuario(2));
        assertNotNull(usuarioServicio.consultarUsuario(1));

        ITable tablaDespuesEsperada = cargarDataSet("/datasets/usuarios-esperado-eliminacion.xml")
                .getTable(TABLA_USUARIOS);
        ITable tablaDespuesActual = obtenerTablaUsuariosOrdenada();

        Assertion.assertEquals(tablaDespuesEsperada, tablaDespuesActual);
    }

    private static IDatabaseConnection crearConexionDbUnit() throws Exception {
        return new DatabaseConnection(ConexionBD.obtenerConexion(), ESQUEMA_BD);
    }

    private static void configurarConexionMySql(DatabaseConfig config) {
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    private IDataSet cargarDataSet(String rutaRecurso) throws Exception {
        try (InputStream stream = getClass().getResourceAsStream(rutaRecurso)) {
            if (stream == null) {
                throw new IllegalStateException("No se encontró el dataset: " + rutaRecurso);
            }
            return new FlatXmlDataSetBuilder()
                    .setColumnSensing(true)
                    .build(stream);
        }
    }

    private ITable obtenerTablaUsuariosOrdenada() throws Exception {
        IDatabaseConnection conexion = getConnection();
        try {
            setUpDatabaseConfig(conexion.getConfig());
            ITable tabla = conexion.createDataSet(new String[] { TABLA_USUARIOS }).getTable(TABLA_USUARIOS);
            return new SortedTable(tabla, new String[] { "id" });
        } finally {
            conexion.close();
        }
    }
}

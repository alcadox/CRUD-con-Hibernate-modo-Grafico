import entidades.DepartamentosClass;
import entidades.EmpleadosClass;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    // Configuración de Hibernate Nativo:
    // 1. Creamos la SessionFactory leyendo el archivo hibernate.cfg.xml.
    // Este objeto se crea una sola vez para toda la aplicación.
    static SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();

    // 2. Abrimos una Session.
    // La Session es nuestro "puente" principal con la base de datos en Hibernate.
    // En aplicaciones reales, se suele abrir y cerrar una sesión por cada operación u "hilo",
    // pero para este ejemplo simple mantendremos una estática abierta.
    static Session session = sessionFactory.openSession();

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        int option;

        do {
            System.out.println("--- Menú Hibernate Clásico ---");
            System.out.println("1. Insertar Registro");
            System.out.println("2. Modificar registro");
            System.out.println("3. Buscar registro");
            System.out.println("4. Borrar registro)");
            System.out.println("5. Salir");
            System.out.print("Selecciona una opción: ");
            option = scan.nextInt();

            switch (option) {
                case 1:
                    System.out.println("----------------Insertar un registro---------------");
                    System.out.println("1. Insertar empleado.");
                    System.out.println("2. Insertar departamento.");
                    System.out.print("Elige una opción: ");
                    int opcion = scan.nextInt();

                    switch (opcion) {
                        case 1:
                            System.out.print("\nNombre: ");
                            scan.nextLine();
                            String nombre = scan.nextLine();
                            System.out.print("\nApellido: ");
                            String apellido = scan.nextLine();
                            System.out.print("\nOficio: ");
                            String oficio = scan.nextLine();
                            System.out.print("\nSalario: ");
                            Double salario = scan.nextDouble();
                            System.out.print("\nNúmero del Departamento: ");
                            int departamento = scan.nextInt();

                            DepartamentosClass dept = session.find(DepartamentosClass.class, departamento);
                            if(dept != null) {
                                guardarEmpleado(new EmpleadosClass(
                                        0, // El ID se autogenera, ponemos 0
                                        nombre,
                                        apellido,
                                        oficio,
                                        Date.valueOf(LocalDate.now()),
                                        salario,
                                        departamento, // Número de departamento (campo simple)
                                        dept // Objeto departamento (relación)
                                ));
                            } else {
                                System.out.println("Error: El departamento indicado no existe.");
                            }
                        break;
                        case 2:
                            System.out.print("\nNombre: ");
                            scan.nextLine();
                            String nombreDepartamento = scan.nextLine();
                            System.out.print("\nLocalización: ");
                            String localizacionDepartamento = scan.nextLine();

                            DepartamentosClass dept2 = session.find(DepartamentosClass.class, nombreDepartamento);
                            if(dept2 == null) {
                                guardarDepartamento(new DepartamentosClass(
                                        0, // El ID se autogenera, ponemos 0
                                        nombreDepartamento,
                                        localizacionDepartamento
                                ));
                            } else {
                                System.out.println("Error: El departamento con el nombre indicado ya existe.");
                            }
                        break;
                    }

                    break;
                case 2:
                    System.out.println("----------------Modificar un registro---------------");
                    System.out.println("1. Modificar empleado.");
                    System.out.println("2. Modificar departamento.");
                    int opcion2 = scan.nextInt();
                    switch (opcion2) {
                        case 1:
                            System.out.println("Modificando empleado...");
                            System.out.print("Introduce el ID del empleado a modificar: ");
                            int idMod = scan.nextInt();
                            // Primero lo traemos a la memoria
                            EmpleadosClass empMod = session.find(EmpleadosClass.class, idMod);
                            modificarEmpleado(empMod);
                            break;
                        case 2:
                            System.out.println("Modificando departamento...");
                            System.out.print("Introduce el ID del departamento a modificar: ");
                            int idDepartamentoModificar = scan.nextInt();
                            // Primero lo traemos a la memoria
                            DepartamentosClass departamento = session.find(DepartamentosClass.class, idDepartamentoModificar);
                            modificarDepartamento(departamento);
                            break;
                    }
                break;

                case 3:
                    System.out.println("----------------Buscar un registro---------------");
                    System.out.println("1. Buscar empleado.");
                    System.out.println("2. Buscar departamento.");
                    int opcion3 = scan.nextInt();
                    switch (opcion3) {
                        case 1:
                            System.out.println("Buscando empleado...");
                            System.out.print("Introduce el ID a buscar: ");
                            int idBus = scan.nextInt();
                            buscarEmpleado(idBus);
                        break;
                        case 2:
                            System.out.println("Buscando departamento...");
                            System.out.print("Introduce el ID a buscar: ");
                            int idDep = scan.nextInt();
                            buscarDepartamento(idDep);
                    }
                    break;
                case 4:
                    System.out.println("----------------Eliminar un registro---------------");
                    System.out.println("1. Eliminar empleado.");
                    System.out.println("2. Eliminar departamento.");
                    int opcion4 = scan.nextInt();
                    switch (opcion4) {
                        case 1:
                            System.out.println("Eliminando empleado...");
                            System.out.print("Introduce el ID a borrar: ");
                            int idDel = scan.nextInt();
                            // Igual que en modificarEmpleado, primero obtenemos el objeto
                            EmpleadosClass empDel = session.find(EmpleadosClass.class, idDel);
                            eliminarEmpleado(empDel);
                        break;
                        case 2:
                            System.out.println("Eliminando departamento...");
                            System.out.print("Introduce el ID a borrar: ");
                            int idDep = scan.nextInt();
                            // Igual que en modificarEmpleado, primero obtenemos el objeto
                            DepartamentosClass departamentoDel = session.find(DepartamentosClass.class, idDep);
                            eliminarDepartamento(departamentoDel);
                    }
                    break;
                case 5:
                    System.out.println("Cerrando sesión y saliendo...");
                    break;
                default:
                    System.out.println("Opción inválida");
            }

        } while (option != 5);

        // Paso final muy importante: Cerrar recursos para liberar conexiones.
        session.close();
        sessionFactory.close();
    }

    private static void guardarEmpleado(EmpleadosClass empleado) {
        // En Hibernate nativo, siempre usamos una Transacción para operaciones de escritura.
        Transaction tx = session.beginTransaction();

        try {
            // save(): Guarda el objeto y devuelve su ID generado (Serializable).
            // A diferencia de persist() de JPA, este método garantiza el INSERT inmediato a veces.
            session.persist(empleado);

            tx.commit(); // Confirmamos los cambios en la BBDD
            System.out.println("Empleado guardado correctamente con ID: " + empleado.getEmpNo());
        } catch (Exception e) {
            if (tx != null) tx.rollback(); // Deshacemos si hay error
            System.out.println("Error al guardar Empleado: " + e.getMessage());
        }
    }

    private static void guardarDepartamento(DepartamentosClass departamento) {
        // En Hibernate nativo, siempre usamos una Transacción para operaciones de escritura.
        Transaction tx = session.beginTransaction();

        try {
            // save(): Guarda el objeto y devuelve su ID generado (Serializable).
            // A diferencia de persist() de JPA, este método garantiza el INSERT inmediato a veces.
            session.persist(departamento);

            tx.commit(); // Confirmamos los cambios en la BBDD
            System.out.println("Departamento guardado correctamente con ID: " + departamento.getDeptNo());
        } catch (Exception e) {
            if (tx != null) tx.rollback(); // Deshacemos si hay error
            System.out.println("Error al guardar Departamento: " + e.getMessage());
        }
    }

    private static void modificarEmpleado(EmpleadosClass e) {
        Scanner sc = new Scanner(System.in);
        if (e != null) {
            Transaction tx = session.beginTransaction();
            try {

                // ---- NOMBRE ----
                System.out.println("Nuevo nombre (dejar vacío para no modificar): ");
                String nombreNuevo = sc.nextLine();
                if (!nombreNuevo.isEmpty()) e.setNombre(nombreNuevo);

                // ---- APELLIDO ----
                System.out.println("Nuevo apellido (dejar vacío para no modificar): ");
                String apellidoNuevo = sc.nextLine();
                if (!apellidoNuevo.isEmpty()) e.setApellido(apellidoNuevo);

                // ---- OFICIO ----
                System.out.println("Nuevo oficio (dejar vacío para no modificar): ");
                String oficioNuevo = sc.nextLine();
                if (!oficioNuevo.isEmpty()) e.setOficio(oficioNuevo);

                // ---- FECHA ALTA ----
                System.out.println("Nueva fecha de alta (yyyy-mm-dd, vacío para no modificar): ");
                String fechaNueva = sc.nextLine();
                if (!fechaNueva.isEmpty()) {
                    e.setFechaAlt(Date.valueOf(fechaNueva));
                }

                // ---- SALARIO ----
                System.out.println("Nuevo salario (vacío para no modificar): ");
                String salarioNuevo = sc.nextLine();
                if (!salarioNuevo.isEmpty()) {
                    e.setSalario(Double.parseDouble(salarioNuevo));
                }

                // ---- DEPARTAMENTO ----
                System.out.println("Nuevo número de departamento (vacío para no modificar): ");
                String deptNuevo = sc.nextLine();
                if (!deptNuevo.isEmpty()) {
                    int deptNo = Integer.parseInt(deptNuevo);
                    DepartamentosClass nuevoDept = session.find(DepartamentosClass.class, deptNo);

                    if (nuevoDept != null) {
                        e.setDepartamentosByDeptNo(nuevoDept);
                    } else {
                        System.out.println("Departamento no existe, no se modifica.");
                    }
                }

                // update(): Método nativo de Hibernate.
                // Fuerza la actualización del registro en la BBDD con los datos del objeto.
                // Si el objeto ya estaba conectado a la sesión, a veces no es necesario llamar a update,
                // pero es buena práctica explícita en ejemplos básicos.
                session.merge(e);

                tx.commit();
                System.out.println("Empleado actualizado.");
            } catch (Exception as) {
                if (tx != null) tx.rollback();
                as.printStackTrace();
            }
        } else {
            System.out.println("El empleado no existe, no se puede modificar Empleado.");
        }
    }

    private static void modificarDepartamento(DepartamentosClass departamento) {
        Scanner sc = new Scanner(System.in);
        if (departamento != null) {
            Transaction tx = session.beginTransaction();
            try {

                // ---- NOMBRE ----
                System.out.println("Nuevo nombre (dejar vacío para no modificar): ");
                String nombreNuevo = sc.nextLine();
                if (!nombreNuevo.isEmpty()) departamento.setDnombre(nombreNuevo);

                // ---- LOCALIZACIÓN ----
                System.out.println("Nueva localización (dejar vacío para no modificar): ");
                String nuevaLocalizacion = sc.nextLine();
                if (!nuevaLocalizacion.isEmpty()) departamento.setLoc(nuevaLocalizacion);

                // update(): Método nativo de Hibernate.
                // Fuerza la actualización del registro en la BBDD con los datos del objeto.
                // Si el objeto ya estaba conectado a la sesión, a veces no es necesario llamar a update,
                // pero es buena práctica explícita en ejemplos básicos.
                session.merge(departamento);

                tx.commit();
                System.out.println("Departamento actualizado.");
            } catch (Exception as) {
                if (tx != null) tx.rollback();
                as.printStackTrace();
            }
        } else {
            System.out.println("El departamento no existe, no se puede modificar.");
        }
    }

    private static void buscarEmpleado(int id) {
        // get(): Método nativo para recuperar por clave primaria.
        // Es similar al find() de JPA. Si no existe, devuelve null.
        // No necesitamos transacción porque es solo lectura.
        EmpleadosClass empleado = session.find(EmpleadosClass.class, id);

        if (empleado != null) {
            System.out.printf("Empleado encontrado: ID %d, Nombre: %s, Salario: %.2f, Dept: %s%n",
                    empleado.getEmpNo(),
                    empleado.getNombre(),
                    empleado.getSalario(),
                    empleado.getDepartamentosByDeptNo().getDnombre());
        } else {
            System.out.println("No se encontró ningún empleado con ese ID.");
        }
    }

    private static void buscarDepartamento(int id) {
        // get(): Método nativo para recuperar por clave primaria.
        // Es similar al find() de JPA. Si no existe, devuelve null.
        // No necesitamos transacción porque es solo lectura.
        DepartamentosClass departamento = session.find(DepartamentosClass.class, id);

        if (departamento != null) {
            System.out.printf("Departamento encontrado: ID %d, Nombre: %s, Localización: %s",
                    departamento.getDeptNo(),
                    departamento.getDnombre(),
                    departamento.getLoc());
        } else {
            System.out.println("No se encontró ningún departamento con ese ID.");
        }
    }

    private static void eliminarEmpleado(EmpleadosClass empleado) {
        if (empleado != null) {
            Transaction tx = session.beginTransaction();
            try {
                // delete(): Método nativo para borrar.
                // Requiere que le pasemos el objeto persistente a eliminarEmpleado.
                session.remove(empleado);

                tx.commit();
                System.out.println("Empleado eliminado con éxito.");
            } catch (Exception e) {
                if (tx != null) tx.rollback();
                System.out.println("Error al eliminarEmpleado: " + e.getMessage());
            }
        } else {
            System.out.println("No se puede borrar un empleado que no existe.");
        }
    }

    private static void eliminarDepartamento(DepartamentosClass departamento) {

        if (departamento != null) {
            Transaction tx = session.beginTransaction();
            try {

                // Comprobamos si hay empleados asociados
                Long numEmpleados = session.createQuery(
                                "select count(e) from EmpleadosClass e where e.departamentosByDeptNo = :dept",
                                Long.class
                        ).setParameter("dept", departamento)
                        .getSingleResult();

                if (numEmpleados > 0) {
                    System.out.println("No se puede borrar el departamento: tiene empleados asociados.");
                    tx.rollback();
                    return;
                }

                // Borrado seguro
                session.remove(departamento);

                tx.commit();
                System.out.println("Departamento eliminado con éxito.");

            } catch (Exception e) {
                if (tx != null) tx.rollback();
                System.out.println("Error al eliminar departamento: " + e.getMessage());
            }
        } else {
            System.out.println("No se puede borrar un departamento que no existe.");
        }
    }
}
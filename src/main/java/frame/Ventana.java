package frame;

import entidades.DepartamentosClass;
import entidades.EmpleadosClass;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;

public class Ventana extends JFrame {

    private final JTextField txtId;
    private final JTextField txtNombre;
    private final JTextField txtApellido;
    private final JTextField txtOficio;
    private final JTextField txtSalario;
    private final JTextField txtDept;

    private static final SessionFactory sessionFactory =
            new Configuration().configure().buildSessionFactory();

    public Ventana() {
        setTitle("Gestión de Empleados");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- PANEL FORMULARIO ----------
        JPanel panelForm = new JPanel(new GridLayout(6, 2, 5, 5));

        panelForm.add(new JLabel("ID Empleado:"));
        txtId = new JTextField();
        panelForm.add(txtId);

        panelForm.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelForm.add(txtNombre);

        panelForm.add(new JLabel("Apellido:"));
        txtApellido = new JTextField();
        panelForm.add(txtApellido);

        panelForm.add(new JLabel("Oficio:"));
        txtOficio = new JTextField();
        panelForm.add(txtOficio);

        panelForm.add(new JLabel("Salario:"));
        txtSalario = new JTextField();
        panelForm.add(txtSalario);

        panelForm.add(new JLabel("ID Departamento:"));
        txtDept = new JTextField();
        panelForm.add(txtDept);

        add(panelForm, BorderLayout.CENTER);

        // ---------- PANEL BOTONES ----------
        JPanel panelBotones = new JPanel(new FlowLayout());

        JButton btnAlta = new JButton("Alta");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");

        panelBotones.add(btnAlta);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);

        add(panelBotones, BorderLayout.SOUTH);

        // ---------- EVENTOS ----------
        btnAlta.addActionListener(e -> altaEmpleado());
        btnBuscar.addActionListener(e -> buscarEmpleado());
        btnModificar.addActionListener(e -> modificarEmpleado());
        btnEliminar.addActionListener(e -> eliminarEmpleado());
    }

    // ================= CRUD =================

    private void altaEmpleado() {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        try {
            double salario = Double.parseDouble(txtSalario.getText());
            int deptId = Integer.parseInt(txtDept.getText());

            DepartamentosClass dept = session.find(DepartamentosClass.class, deptId);
            if (dept == null) {
                JOptionPane.showMessageDialog(this, "El departamento no existe");
                return;
            }

            EmpleadosClass emp = new EmpleadosClass(
                    0,
                    txtNombre.getText(),
                    txtApellido.getText(),
                    txtOficio.getText(),
                    Date.valueOf(LocalDate.now()),
                    salario,
                    deptId,
                    dept
            );

            session.persist(emp);
            tx.commit();

            JOptionPane.showMessageDialog(this, "Empleado insertado correctamente");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salario o Departamento inválido");
            tx.rollback();
        } catch (Exception ex) {
            tx.rollback();
            JOptionPane.showMessageDialog(this, "Error al insertar empleado");
        } finally {
            session.close();
        }
    }

    private void buscarEmpleado() {

        try (Session session = sessionFactory.openSession()) {
            int id = Integer.parseInt(txtId.getText());
            EmpleadosClass emp = session.find(EmpleadosClass.class, id);

            if (emp == null) {
                JOptionPane.showMessageDialog(this, "Empleado no encontrado");
                return;
            }

            txtNombre.setText(emp.getNombre());
            txtApellido.setText(emp.getApellido());
            txtOficio.setText(emp.getOficio());
            txtSalario.setText(String.valueOf(emp.getSalario()));
            txtDept.setText(String.valueOf(emp.getDepartamentosByDeptNo().getDeptNo()));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }

    private void modificarEmpleado() {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        try {
            int id = Integer.parseInt(txtId.getText());
            EmpleadosClass emp = session.find(EmpleadosClass.class, id);

            if (emp == null) {
                JOptionPane.showMessageDialog(this, "Empleado no existe");
                return;
            }

            emp.setNombre(txtNombre.getText());
            emp.setApellido(txtApellido.getText());
            emp.setOficio(txtOficio.getText());
            emp.setSalario(Double.parseDouble(txtSalario.getText()));

            int deptId = Integer.parseInt(txtDept.getText());
            DepartamentosClass dept = session.find(DepartamentosClass.class, deptId);

            if (dept == null) {
                JOptionPane.showMessageDialog(this, "Departamento no válido");
                return;
            }

            emp.setDepartamentosByDeptNo(dept);

            session.merge(emp);
            tx.commit();

            JOptionPane.showMessageDialog(this, "Empleado modificado");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Datos numéricos incorrectos");
            tx.rollback();
        } catch (Exception ex) {
            tx.rollback();
            JOptionPane.showMessageDialog(this, "Error al modificar");
        } finally {
            session.close();
        }
    }

    private void eliminarEmpleado() {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        try {
            int id = Integer.parseInt(txtId.getText());
            EmpleadosClass emp = session.find(EmpleadosClass.class, id);

            if (emp == null) {
                JOptionPane.showMessageDialog(this, "Empleado no existe");
                return;
            }

            session.remove(emp);
            tx.commit();

            JOptionPane.showMessageDialog(this, "Empleado eliminado");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
            tx.rollback();
        } catch (Exception ex) {
            tx.rollback();
            JOptionPane.showMessageDialog(this, "Error al eliminar");
        } finally {
            session.close();
        }
    }
}

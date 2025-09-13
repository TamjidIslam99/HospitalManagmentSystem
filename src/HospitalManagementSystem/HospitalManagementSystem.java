package HospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class HospitalManagementSystem {
    private static final String url ="jdbc:mysql://localhost:3306/hospital";
    private static final String user ="root";
    private static final String password ="12345";


    public static void main(String[] args) {
        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");

        }
        catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        Scanner scanner=new Scanner(System.in);
        try
        {
            Connection connection = DriverManager.getConnection(url,user,password);
            Patient patient = new Patient(connection,scanner);
            Doctor doctor = new Doctor(connection);
            while (true){
                System.out.println("Hospital Management System");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patient Details");
                System.out.println("3. View Doctor");
                System.out.println("4. Book Appointment");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                switch (choice){
                    case 1:
                        patient.addPatient();
                        System.out.println();
                        break;
                    case 2:
                        patient.viewPatient();
                        System.out.println();
                        break;

                    case 3:
                        doctor.viewDoctors();
                        System.out.println();
                        break;

                    case 4:
                        bookAppointment(patient,doctor,connection,scanner);
                        System.out.println();
                        break;
                    case 5:
                        return;
                    default:
                        System.out.println("Invalid choice");
                        break;

                }

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void bookAppointment(Patient patient , Doctor doctor ,Connection connection,Scanner scanner) throws SQLException {

        System.out.println("Enter Patient ID");
        int patientID = scanner.nextInt();
        System.out.println("Enter Doctor ID");
        int doctorID = scanner.nextInt();
        System.out.println("Enter Appointment Date: ");
        String appointmentDate = scanner.next();
        if(patient.getPatientById(patientID)&&doctor.getDoctorById(doctorID)){
            if(checkDoctorAvailability(doctorID,appointmentDate, connection))
            {
                String appointmentQuery = "INSERT INTO appointment(patient_id,doctor_id, appointment_date) VALUES (?,?,?)";
                try
                {
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1,patientID);
                    preparedStatement.setInt(2,doctorID);
                    preparedStatement.setString(3,appointmentDate);
                    int rowsaffected = preparedStatement.executeUpdate();
                    if(rowsaffected>0){
                        System.out.println("Appointment Booked!");
                    }
                    else
                    {
                        System.out.println("Appointment Not Booked!");
                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            else
            {
                System.out.println("Doctor Not Available");
            }
        }
        else
        {
            System.out.println("Invalid Patient ID or Doctor ID");
        }
    }
    public static boolean checkDoctorAvailability(int doctorId ,String appointmentDate, Connection connection) throws SQLException {
        String query= "SELECT COUNT(*) FROM appointment WHERE doctor_id=? AND appointment_date=?";
        PreparedStatement preparedStatement = connection.prepareStatement(query);
        preparedStatement.setInt(1,doctorId);
        preparedStatement.setString(2,appointmentDate);
        ResultSet resultSet = preparedStatement.executeQuery();
        if(resultSet.next())
        {
            int count = resultSet.getInt(1);
            if(count==0)
            {
                return true;
            }
            else {
                return false;
            }
        }
        return false;
    }
}

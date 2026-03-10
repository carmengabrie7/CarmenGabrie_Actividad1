package Binarios;

import java.io.IOException;
import java.util.Scanner;


public class Empresa {
    public static void main(String[] args) throws IOException{
        Scanner lea=new Scanner(System.in);
        EmpleadoManager empMan = new EmpleadoManager();
        
        int opcion =0;
        while(opcion !=7){
        System.out.println("\n**** MENU PRINCIPAL ****");
        System.out.println("1- Agregar Empleados");
        System.out.println("2- Listar Empleados (NO DESPEDIDOS)");
        System.out.println("3- Agregar Venta a Empleado");
        System.out.println("4- Pagar Empleado");
        System.out.println("5- Despedir Empleado");
        System.out.println("6- Reporte de Empleado");
        System.out.println("7- Salir");
        System.out.print("\n Escoja una opcion: ");
        
        opcion = lea.nextInt();
        lea.nextLine(); 
        
        switch (opcion){
            case 1:
    System.out.print("Nombre de Empleado: ");
    String nombre = lea.nextLine();
    
    System.out.print("Salario: ");
    double salary = lea.nextDouble();
    
    empMan.addEmployee(nombre, salary);
    break;
                
            case 2:
                System.out.println("***********");
                System.out.println("");
                empMan.employeeList();
                break;
                
            case 3:
           
                System.out.println("Codigo empleado: ");
                int code = lea.nextInt();
                
                System.out.println("Mes: ");
                int mes = lea.nextInt();
                
                System.out.println("Monto venta: ");
                double monto = lea.nextDouble();
                
                empMan.addSaleTo(code, monto);
                break;
                
            case 4:
                System.out.println("Codigo empleado: ");
                int codeP = lea.nextInt();
                
                empMan.payEmployee(codeP);
                break;
                
            case 5:
                System.out.println("Codigo empleado: ");
                int codeF = lea.nextInt();
                
                empMan.fireEmployee(codeF);
                break;
                
            case 6:
                System.out.println("Codigo empleado: ");
                int codeR =lea.nextInt();
                
                empMan.printEmployee(codeR);
                break;   
                
            case 7:
                System.out.println("Saliendo del programa...");
                break;
      
        }       
        }
        
    }
}

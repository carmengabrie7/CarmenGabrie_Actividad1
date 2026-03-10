package Binarios;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

public class EmpleadoManager {
    /*
    Formato:
    1- File Codigos.emp:
    int code -> 4 bytes (Mantener)
    
    2- File Empleados.emp:
    int code 
    String name -> bytes indefinidos
    double salary -> 8 bytes
    long fechaContratacion (cuando registramos el empleado)
    long fechaDespido (se va actualizar al elegir la opcion despido) -> 8 bytes
    */
    
    private RandomAccessFile rcods;
    private RandomAccessFile remps;
    
    public EmpleadoManager (){
        
        try {
            
        File mf=new File("company");
        mf.mkdir();
            rcods = new RandomAccessFile("company/Codigos.emp","rw");
            remps = new RandomAccessFile("company/Empleados.emp","rw");
          
        //Inicializar un dato para el archivo de codigo    
           initCode();
        
            
        }catch(IOException e){
            System.out.println("Error!");
        }   
    }
    
    //aca no se ocupa el puntero, ya que estamos inicializando el archivo / no tiene nada aun.
    private void initCode()throws IOException{
        if (rcods.length()==0){
            rcods.writeInt(1);
        }
    }
    
    //usa .seek para volver a 0 porque el puntero quedo en 4 bytes. lo movemos a 0 porque ahi se encuentra la info que deseamos extraer.
    private int getCode()throws IOException{
        rcods.seek(0);
        int code=rcods.readInt();
        
        rcods.seek(0); //otra vez en 0, porque readInt movio el puntero.
        rcods.writeInt(code+1);
        return code;
    }
    
    public void addEmployee(String nombre, double Salary) throws IOException{
        remps.seek(remps.length());
        int code=getCode();
        remps.writeInt(code);
        remps.writeUTF(nombre);
        remps.writeDouble(Salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis()); //-> fechaContratacion
        remps.writeLong(0); //-> fechaDespedio: 0 porque no ha pasado
        
        //Crear Folder del Empleado
        createEmployeeFolders(code);
        
    }
    
    //Al contratar un empleado se le crea un folder llamado "Empleado (codigo)"
    private String employeeFolder(int code){
        return "company/empleado "+code;
    }
    
    private RandomAccessFile salesFileFor(int code) throws IOException{
        //Saber cual es la direccion padre donde se guardan los archivos de venta
        String dirPadre = employeeFolder(code);
        //Obtener anio actual, ya que las ventas se guardan anuales
        int year = Calendar.getInstance().get(Calendar.YEAR);
        
        //Crear Direccion donde va a contenter la referencia del archivo
        String dir= dirPadre+"/ventas "+year+".emp";
        return new RandomAccessFile(dir,"rw");
    }
    
    /*
    Formato VentasYear.emp
    double saldo
    boolean estadoPago -> por mes
    */
    
    private void createYearSalesFileFor(int code) throws IOException{
        RandomAccessFile rVenta = salesFileFor(code);
        if(rVenta.length()==0){
            for (int mes=0;mes<12;mes++){ //inicializamos cada mes que contenga en 0
                rVenta.writeDouble(0);
                rVenta.writeBoolean(false);
            }
        }
    }
    
    private void createEmployeeFolders(int code) throws IOException{
         File dir = new File(employeeFolder(code));
         dir.mkdir();
         createYearSalesFileFor(code);
    }
    
    public void employeeList() throws IOException{
        remps.seek(0);
        while(remps.getFilePointer()<remps.length()){
            int code=remps.readInt();
            String name=remps.readUTF();
            double salary=remps.readDouble();
            Date dateH = new Date(remps.readLong());
            if(remps.readLong()==0){
                System.out.println(code+" - "+name+" - "+salary+"$ - "+dateH);
            }
        }
    }
    
    private boolean isEmployeeActive(int code) throws IOException{
        remps.seek(0);
        while (remps.getFilePointer()<remps.length()){
            int cod = remps.readInt();
            long pos = remps.getFilePointer();
            remps.readUTF();
            remps.skipBytes(16);
            if (remps.readLong()==0 && cod==code){
                remps.seek(pos);
                return true; // esta despedido = no activo
             }
        }
        return false; 
    }
    
    public boolean fireEmployee(int code) throws IOException{
        if (isEmployeeActive(code)){
            String name = remps.readUTF();
            remps.skipBytes(16);
            remps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a: "+name);
            return true;
        }
        return false;
    }
    
    public void addSaleTo(int code,double venta)throws IOException{
        if (isEmployeeActive(code)){
            RandomAccessFile sales = salesFileFor(code);
            int pos=Calendar.getInstance().get(Calendar.MONTH)*9; //9 -> cantidad de bytes por registro
            sales.seek(pos);
            double monto = sales.readDouble();
                sales.seek(pos);
                sales.writeDouble(venta+monto);         
        }
    }
    
    private RandomAccessFile billsFilefor(int code) throws IOException{
        String dirPadre = employeeFolder(code);
        String dir = dirPadre + "/recibos.emp";
        
        RandomAccessFile recibos = new RandomAccessFile (dir, "rw");
        return recibos;
    }
    
    /*
    Formato billsFilefor:
    - Long FechaPago (8 bytes)
    - double sueldoCalculado (8 bytes)
    - double deduction (8 bytes)
    - int year (4 bytes)
    - int mes (4 bytes)
    */
    
    public void payEmployee(int code) throws IOException{
        if (!isEmployeeActive(code)){
            System.out.println("No se puedo pagar.");
            return;
        }
        
        Calendar fecha = Calendar.getInstance();
        int year = fecha.get(Calendar.YEAR);
        int month = fecha.get(Calendar.MONTH);
        
        RandomAccessFile sales = salesFileFor(code);
        int pos = month*9;
        sales.seek(pos);
        
        double ventas = sales.readDouble();
        boolean pagado = sales.readBoolean();
        
        if (pagado){
            System.out.println("No se pudo pagar.");
            return;
        }
        
        String name = " ";
        double salary=0;
        
        remps.seek(0);
        while (remps.getFilePointer()<remps.length()){
            int cod = remps.readInt();
            String nombre = remps.readUTF();
            double sal = remps.readDouble();
            remps.skipBytes(16);
            
            if (cod==code){
               name = nombre;
               salary = sal;
               break;
            } 
        }
        
        double sueldo = salary + (ventas * 0.10);
        double deduction = salary*0.035;
        double total= salary - deduction;
        
        RandomAccessFile recibos = billsFilefor(code);
        recibos.seek(recibos.length());
        
            recibos.writeLong(new Date().getTime());
            recibos.writeDouble(sueldo);
            recibos.writeDouble(deduction);
            recibos.writeInt(year);
            recibos.writeInt(month);
            
            sales.seek(pos + 8);
            sales.writeBoolean(true);
            
            System.out.println("Empleado "+name+ " se le pago Lps. " + total);
        }
        
        
    private boolean isEmployeePayed(int code) throws IOException{
        RandomAccessFile sales = salesFileFor(code);
        int month = Calendar.getInstance().get(Calendar.MONTH);
        int pos = month*9;
        
        sales.seek(pos);
        sales.skipBytes(8);
        boolean pagado = sales.readBoolean();
        
        return pagado;
    }
    
    public void printEmployee(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()){
            int cod = remps.readInt();
            String name = remps.readUTF();
            double salary = remps.readDouble();
            long fechaH = remps.readLong();
            remps.skipBytes(8);
            
            if (cod == code){
                System.out.println("Codigo: "+cod);
                System.out.println("Nombre: "+name);
                System.out.println("Salario: "+salary);
                System.out.println("Fecha de contratacion: "+ new Date(fechaH));
                
                break;
            }
        }
        
        RandomAccessFile sales = salesFileFor(code);
        
        double total =0;
        for (int mes=0; mes<12; mes++){
            double ventas= sales.readDouble();
            boolean pagado = sales.readBoolean();
            
            System.out.println("Mes " +(mes+1) + " : " +ventas);
            total += ventas;
        }
        
        System.out.println("Total de ventas del año: " +total);
        
        RandomAccessFile recibos = billsFilefor(code);
        
        int contador =0;
        
        while (recibos.getFilePointer()<recibos.length()){
            recibos.skipBytes(32);
            contador++;
        }
        System.out.println("Total de pagos realizados: "+contador);
    }
        
        
        
        
    }
    
    /* public void payEmployee(int code) throws IOException{
        if (isEmployeeActive(code)){
            RandomAccessFile sales = salesFileFor(code);
            double total=0;
        for (int mes=0; mes <12; mes++){
            
            int pos = mes*9;
            sales.seek(pos);
            
            double saldo = sales.readDouble();
            boolean estado = sales.readBoolean();
            
            if(!estado){
                total += saldo;
                
                sales.seek(pos + 8);
                sales.writeBoolean(true);
            }
        }
        
        System.out.println("Total pagado: "+total);
    }
        }*/
    
    
    
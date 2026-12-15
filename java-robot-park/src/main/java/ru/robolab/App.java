package ru.robolab;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/** Учебная система управления парком роботов. */
public class App {
 enum Status { FREE, BUSY, MAINTENANCE, RETIRED }
 enum Kind { WHEELED, MANIPULATOR, DRONE }

 // Абстракция: общие характеристики робота определены один раз.
 static abstract class Robot {
  private final String id; private String name; private Status status=Status.FREE;
  Robot(String id,String name) {
   if(id==null||id.isBlank()||name==null||name.isBlank()) throw new IllegalArgumentException("ID и название обязательны");
   this.id=id; this.name=name;
  }
  String id(){return id;} String name(){return name;} Status status(){return status;}
  void setStatus(Status s){status=Objects.requireNonNull(s);}
  abstract Kind kind();
  String summary(){return id+" | "+name+" | "+kind()+" | "+status;}
 }
 static final class WheeledRobot extends Robot { WheeledRobot(String i,String n){super(i,n);} Kind kind(){return Kind.WHEELED;} }
 static final class ManipulatorRobot extends Robot { ManipulatorRobot(String i,String n){super(i,n);} Kind kind(){return Kind.MANIPULATOR;} }
 static final class DroneRobot extends Robot { DroneRobot(String i,String n){super(i,n);} Kind kind(){return Kind.DRONE;} }
 record MaintenanceRecord(String robotId, LocalDate date, String note) {}

 // Хранилище отделено от бизнес-логики: Map обеспечивает поиск по ID.
 static class RobotRepository {
  private final Map<String,Robot> data=new LinkedHashMap<>();
  void add(Robot r){if(data.putIfAbsent(r.id(),r)!=null)throw new IllegalArgumentException("ID уже существует");}
  Optional<Robot> find(String id){return Optional.ofNullable(data.get(id));}
  java.util.List<Robot> all(){return new Arrayjava.util.List<>(data.values());}
 }
 static class ParkService {
  private final RobotRepository repo; private final java.util.List<MaintenanceRecord> records=new Arrayjava.util.List<>();
  ParkService(RobotRepository r){repo=r;}
  void register(String id,String name,Kind k){
   Robot r=switch(k){case WHEELED->new WheeledRobot(id,name);case MANIPULATOR->new ManipulatorRobot(id,name);case DRONE->new DroneRobot(id,name);};
   repo.add(r);
  }
  java.util.List<Robot> list(){return repo.all();}
  java.util.List<Robot> search(String q){String x=q.toLowerCase(Locale.ROOT);return list().stream().filter(r->r.id().toLowerCase(Locale.ROOT).contains(x)||r.name().toLowerCase(Locale.ROOT).contains(x)).toList();}
  void status(String id,Status s){repo.find(id).orElseThrow(()->new IllegalArgumentException("Робот не найден")).setStatus(s);}
  void maintenance(String id,String note){status(id,Status.MAINTENANCE);records.add(new MaintenanceRecord(id,LocalDate.now(),note));}
  java.util.List<MaintenanceRecord> records(){return List.copyOf(records);}
 }

 // Сервер обрабатывает запросы параллельно; одна строка протокола = одна команда.
 static class ParkServer implements AutoCloseable {
  final ParkService service; final int port; volatile boolean running; ServerSocket socket; ExecutorService pool;
  ParkServer(ParkService s,int p){service=s;port=p;}
  void start() throws IOException {
   socket=new ServerSocket(port);running=true;pool=Executors.newCachedThreadPool();
   while(running){try{Socket c=socket.accept();pool.submit(()->handle(c));}catch(SocketException e){if(running)throw e;}}
  }
  void handle(Socket c){
   try(c;var in=new BufferedReader(new InputStreamReader(c.getInputStream()));var out=new PrintWriter(c.getOutputStream(),true)){
    String[] p=in.readLine().split("\\|",-1);
    String result;
    try{result=switch(p[0]){
     case "LIST"->service.list().stream().map(Robot::summary).collect(Collectors.joining("; "));
     case "ADD"->{service.register(p[1],p[2],Kind.valueOf(p[3]));yield "OK: робот добавлен";}
     case "SEARCH"->service.search(p[1]).stream().map(Robot::summary).collect(Collectors.joining("; "));
     case "STATUS"->{service.status(p[1],Status.valueOf(p[2]));yield "OK: статус изменён";}
     case "MAINT"->{service.maintenance(p[1],p[2]);yield "OK: ТО записано";}
     default->"ERROR: неизвестная команда";};}catch(Exception e){result="ERROR: "+e.getMessage();}
    out.println(result.isBlank()?"Записей нет":result);
   }catch(IOException ignored){}
  }
  public void close() throws IOException {running=false;if(socket!=null)socket.close();if(pool!=null)pool.shutdownNow();}
 }
 // Клиентский класс скрывает сетевые детали от Swing-интерфейса.
 static class ParkClient {
  final String host;final int port;ParkClient(String h,int p){host=h;port=p;}
  String send(String command)throws IOException{
   try(Socket s=new Socket(host,port);var out=new PrintWriter(s.getOutputStream(),true);var in=new BufferedReader(new InputStreamReader(s.getInputStream()))){out.println(command);return in.readLine();}
  }
 }
 static void gui(String host,int port){
  SwingUtilities.invokeLater(()->{
   ParkClient client=new ParkClient(host,port);JFrame f=new JFrame("Парк роботов");
   JTextArea result=new JTextArea(15,60);result.setEditable(false);
   JTextField id=new JTextField(7),name=new JTextField(10),query=new JTextField(8);
   JComboBox<Kind> kind=new JComboBox<>(Kind.values());JComboBox<Status> status=new JComboBox<>(Status.values());
   JPanel p=new JPanel(new FlowLayout());JButton add=new JButton("Добавить"),list=new JButton("Список"),find=new JButton("Поиск"),change=new JButton("Статус");
   p.add(new JLabel("ID"));p.add(id);p.add(new JLabel("Название"));p.add(name);p.add(kind);p.add(add);p.add(list);p.add(query);p.add(find);p.add(status);p.add(change);
   Runnable refresh=()->{try{result.setText(client.send("LIST"));}catch(Exception e){result.setText("Нет соединения: "+e.getMessage());}};
   add.addActionListener(e->{try{result.setText(client.send("ADD|"+id.getText()+"|"+name.getText()+"|"+kind.getSelectedItem()));}catch(Exception x){result.setText(x.getMessage());}});
   list.addActionListener(e->refresh.run());
   find.addActionListener(e->{try{result.setText(client.send("SEARCH|"+query.getText()));}catch(Exception x){result.setText(x.getMessage());}});
   change.addActionListener(e->{try{result.setText(client.send("STATUS|"+id.getText()+"|"+status.getSelectedItem()));}catch(Exception x){result.setText(x.getMessage());}});
   f.add(p,BorderLayout.NORTH);f.add(new JScrollPane(result),BorderLayout.CENTER);f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);f.pack();f.setLocationRelativeTo(null);f.setVisible(true);refresh.run();
  });
 }
 public static void main(String[] args)throws Exception{
  ParkService s=new ParkService(new RobotRepository());
  if(args.length>0&&args[0].equalsIgnoreCase("server")){
   s.register("R-001","Патрульная платформа",Kind.WHEELED);s.register("R-002","Манипулятор М-2",Kind.MANIPULATOR);s.register("R-003","Инспекционный дрон",Kind.DRONE);
   int port=args.length>1?Integer.parseInt(args[1]):5050;System.out.println("Сервер запущен, порт "+port);new ParkServer(s,port).start();
  }else{String host=args.length>1?args[1]:"127.0.0.1";int port=args.length>2?Integer.parseInt(args[2]):5050;gui(host,port);}
 }
}
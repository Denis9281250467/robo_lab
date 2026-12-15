package ru.robolab;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ParkServiceTest {
 App.ParkService service(){return new App.ParkService(new App.RobotRepository());}
 @Test void registrationAndSearch(){var s=service();s.register("R1","Инспекционный дрон",App.Kind.DRONE);assertEquals("R1",s.search("дрон").get(0).id());}
 @Test void duplicateIdRejected(){var s=service();s.register("R1","Первый",App.Kind.WHEELED);assertThrows(IllegalArgumentException.class,()->s.register("R1","Второй",App.Kind.DRONE));}
 @Test void statusChanges(){var s=service();s.register("R1","Платформа",App.Kind.WHEELED);s.status("R1",App.Status.BUSY);assertEquals(App.Status.BUSY,s.list().get(0).status());}
 @Test void unknownRobotRejected(){var s=service();assertThrows(IllegalArgumentException.class,()->s.status("X",App.Status.BUSY));}
 @Test void maintenanceIsRecorded(){var s=service();s.register("R1","Дрон",App.Kind.DRONE);s.maintenance("R1","Проверка датчиков");assertEquals(App.Status.MAINTENANCE,s.list().get(0).status());assertEquals(1,s.records().size());}
}
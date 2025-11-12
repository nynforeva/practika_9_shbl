import java.util.*;

class RoomBookingSystem {
    void book(String g){System.out.println(g+" забронировал номер.");}
    void cancel(String g){System.out.println("бронирование "+g+" отменено.");}
}

class RestaurantSystem {
    void table(String g){System.out.println("стол  "+g+" забронирован.");}
    void meal(String g){System.out.println(g+" заказал блюда.");}
}

class EventSystem {
    void event(String n){System.out.println("мероприятие '"+n+"' подготовлено.");}
    void equip(String n){System.out.println("оборудование для '"+n+"' заказано.");}
}

class CleaningSystem {
    void plan(String r){System.out.println("Уборка назначена: "+r);}
    void now(String r){System.out.println("Уборка выполнена: "+r);}
}

class TaxiSystem {
    void call(String g){System.out.println("Такси вызвано для "+g);}
}

class HotelFacade {
    RoomBookingSystem room=new RoomBookingSystem();
    RestaurantSystem rest=new RestaurantSystem();
    EventSystem event=new EventSystem();
    CleaningSystem clean=new CleaningSystem();
    TaxiSystem taxi=new TaxiSystem();
    void roomWithServices(String g){
        System.out.println("Комплексное бронирование для "+g);
        room.book(g);
        rest.meal(g);
        clean.plan("номер "+g);
    }
    void organizeEvent(String n){
        System.out.println("▶ Организация: "+n);
        event.event(n);
        event.equip(n);
        room.book("гостей "+n);
    }
    void dinnerTaxi(String g){
        System.out.println("Ужин для "+g);
        rest.table(g);
        taxi.call(g);
    }
    void cancel(String g){
        room.cancel(g);
        System.out.println("Отмена всех услуг для "+g);
    }
    void cleanNow(String r){clean.now(r);}
}

interface OrgUnit{
    String name();
    double cost();
    int count();
    void show(String p);
}

class Worker implements OrgUnit{
    String n,p;
    double s;
    Worker(String n,String p,double s){this.n=n;this.p=p;this.s=s;}
    public String name(){return n;}
    public double cost(){return s;}
    public int count(){return 1;}
    public void show(String pre){System.out.println(pre+"👤 "+n+" ("+p+") "+s+"₸");}
}

class TempWorker extends Worker{
    TempWorker(String n,String p,double s){super(n,p,s);}
    public double cost(){return 0;}
}

class Department implements OrgUnit{
    String n;
    List<OrgUnit> list=new ArrayList<>();
    Department(String n){this.n=n;}
    void add(OrgUnit o){list.add(o);}
    public String name(){return n;}
    public double cost(){return list.stream().mapToDouble(OrgUnit::cost).sum();}
    public int count(){return list.stream().mapToInt(OrgUnit::count).sum();}
    public void show(String p){
        System.out.println(p+"🏢 "+n+" — "+cost()+"₸ / "+count()+" чел.");
        for(OrgUnit o:list)o.show(p+"   ");
    }
    OrgUnit find(String t){
        for(OrgUnit o:list){
            if(o.name().equalsIgnoreCase(t))return o;
            if(o instanceof Department){
                OrgUnit f=((Department)o).find(t);
                if(f!=null)return f;
            }
        }
        return null;
    }
}

public class Main{
    public static void main(String[]a){
        System.out.println("фасад");
        HotelFacade h=new HotelFacade();
        h.roomWithServices("Юлия Колобок");
        System.out.println();
        h.organizeEvent("ООП груп");
        System.out.println();
        h.dinnerTaxi("Женис Берикович");
        System.out.println();
        h.cleanNow("номер Юлия Колобок");
        System.out.println();
        h.cancel("Алина");

        System.out.println("\nкомпоновщик");
        Department corp=new Department("Компания");
        Department dev=new Department("Разработка");
        Department hr=new Department("Кадры");
        dev.add(new Worker("Ермек","Backend",400000));
        dev.add(new Worker("Константин Диджей флоки","Frontend",380000));
        dev.add(new TempWorker("Юрий","QA",200000));
        hr.add(new Worker("Аружан","HR",330000));
        hr.add(new Worker("Джалель","Рекрутер",310000));
        corp.add(new Worker("Динара","Директор",600000));
        corp.add(dev);
        corp.add(hr);
        corp.show("");
        System.out.println("\nПоиск: Ая");
        OrgUnit f=((Department)corp).find("Ая");
        if(f!=null)f.show("   ");
    }
}

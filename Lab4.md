Отчёт по лабораторной работе №4

Обобщённое программирование\. Использование стандартной библиотеки С\+\+

__1\. Цель работы__

Изучение методов обобщённого программирования и использование стандартной библиотеки С\+\+\. Написать программу, реализующую методы обобщённого программирования, на основе объектной парк роботов отдела робототехники: применить шаблонные классы и функции, контейнеры и алгоритмы STL, реализовать консольный интерфейс\.

__2\. Листинг программы__

\#include <iostream>

\#include <iomanip>

\#include <string>

\#include <vector>

\#include <map>

\#include <memory>

\#include <algorithm>

\#include <numeric>

\#include <functional>

\#include <limits>

enum class RobotStatus \{ Free, Busy, Maintenance, Retired \};

enum class RobotType   \{ Wheeled, Manipulator, Drone \};

enum class TaskStatus  \{ New, Assigned, Done, Cancelled \};

enum class OperatorRole\{ Engineer, Technician, Manager \};

std::string toString\(RobotStatus s\) \{

    switch \(s\) \{

        case RobotStatus::Free:        return "Свободен";

        case RobotStatus::Busy:        return "В работе";

        case RobotStatus::Maintenance: return "На ТО";

        case RobotStatus::Retired:     return "Списан";

    \}

    return "?";

\}

std::string toString\(RobotType t\) \{

    switch \(t\) \{

        case RobotType::Wheeled:     return "Колёсная";

        case RobotType::Manipulator: return "Манипулятор";

        case RobotType::Drone:       return "Дрон";

    \}

    return "?";

\}

std::string toString\(TaskStatus s\) \{

    switch \(s\) \{

        case TaskStatus::New:       return "Новая";

        case TaskStatus::Assigned:  return "Назначена";

        case TaskStatus::Done:      return "Выполнена";

        case TaskStatus::Cancelled: return "Отменена";

    \}

    return "?";

\}

class Component \{

protected:

    std::string name;

    double resourceHours;

public:

    Component\(std::string n, double rh\) : name\(std::move\(n\)\), resourceHours\(rh\) \{\}

    virtual ~Component\(\) = default;

    virtual std::string category\(\) const = 0;

    virtual void print\(\) const \{

        std::cout << name << " \(" << category\(\)

                  << "\), ресурс: " << resourceHours << " ч";

    \}

\};

class Sensor : public Component \{

    double range; std::string units;

public:

    Sensor\(std::string n, double rh, double r, std::string u\)

        : Component\(std::move\(n\), rh\), range\(r\), units\(std::move\(u\)\) \{\}

    std::string category\(\) const override \{ return "Датчик"; \}

    void print\(\) const override \{

        Component::print\(\);

        std::cout << ", диапазон: " << range << " " << units;

    \}

\};

class Actuator : public Component \{

    double torqueNm, maxSpeedRpm;

public:

    Actuator\(std::string n, double rh, double t, double s\)

        : Component\(std::move\(n\), rh\), torqueNm\(t\), maxSpeedRpm\(s\) \{\}

    std::string category\(\) const override \{ return "Исполнительное устройство"; \}

\};

class Task \{

protected:

    int id, priority, durationMin;

    RobotType requiredType;

    TaskStatus status;

    std::string assigneeId;

public:

    Task\(int i, int p, int d, RobotType rt\)

        : id\(i\), priority\(p\), durationMin\(d\),

          requiredType\(rt\), status\(TaskStatus::New\) \{\}

    virtual ~Task\(\) = default;

    virtual std::string description\(\) const = 0;

    bool isAssignable\(RobotType rt\) const \{

        return status == TaskStatus::New && requiredType == rt;

    \}

    void assign\(const std::string& rid\) \{ assigneeId = rid; status = TaskStatus::Assigned; \}

    void complete\(\) \{ status = TaskStatus::Done; \}

    int getId\(\) const \{ return id; \}

    int getPriority\(\) const \{ return priority; \}

    int getDuration\(\) const \{ return durationMin; \}

    RobotType getRequiredType\(\) const \{ return requiredType; \}

    TaskStatus getStatus\(\) const \{ return status; \}

    void print\(\) const \{

        std::cout << "  \#" << id << " \[" << toString\(requiredType\)

                  << ", приоритет " << priority << ", "

                  << durationMin << " мин, " << toString\(status\) << "\] "

                  << description\(\);

        if \(\!assigneeId\.empty\(\)\) std::cout << " — исполнитель: " << assigneeId;

        std::cout << "\\n";

    \}

\};

class PatrolTask : public Task \{

    std::string area;

public:

    PatrolTask\(int i, int p, int d, std::string a\)

        : Task\(i, p, d, RobotType::Drone\), area\(std::move\(a\)\) \{\}

    std::string description\(\) const override \{ return "Патрулирование зоны " \+ area; \}

\};

class PickAndPlaceTask : public Task \{

    double objectWeightKg;

public:

    PickAndPlaceTask\(int i, int p, int d, double w\)

        : Task\(i, p, d, RobotType::Manipulator\), objectWeightKg\(w\) \{\}

    std::string description\(\) const override \{

        return "Захват/перемещение " \+ std::to\_string\(objectWeightKg\) \+ " кг";

    \}

\};

class InspectionTask : public Task \{

    std::string zone;

public:

    InspectionTask\(int i, int p, int d, std::string z\)

        : Task\(i, p, d, RobotType::Wheeled\), zone\(std::move\(z\)\) \{\}

    std::string description\(\) const override \{ return "Инспекция " \+ zone; \}

\};

class Robot \{

protected:

    std::string invNumber, model;

    int year;

    RobotStatus status;

    double hoursWorked;

public:

    Robot\(std::string inv, std::string m, int y\)

        : invNumber\(std::move\(inv\)\), model\(std::move\(m\)\),

          year\(y\), status\(RobotStatus::Free\), hoursWorked\(0\.0\) \{\}

    virtual ~Robot\(\) = default;

    virtual double powerConsumption\(\) const = 0;

    virtual std::string typeName\(\) const = 0;

    virtual RobotType type\(\) const = 0;

    void performTask\(const Task& task\) \{

        if \(status \!= RobotStatus::Free\) \{

            std::cout << "  \! Робот " << invNumber << " не свободен \("

                      << toString\(status\) << "\)\\n";

            return;

        \}

        status = RobotStatus::Busy;

        performTaskImpl\(task\);

        hoursWorked \+= task\.getDuration\(\) / 60\.0;

        status = RobotStatus::Free;

    \}

    void setStatus\(RobotStatus s\) \{ status = s; \}

    RobotStatus getStatus\(\) const \{ return status; \}

    double getHoursWorked\(\) const \{ return hoursWorked; \}

    const std::string& getId\(\) const \{ return invNumber; \}

    void printInfo\(\) const \{

        std::cout << "  " << invNumber << " | " << model << " | " << typeName\(\)

                  << " | " << year << " г\. | " << toString\(status\)

                  << " | наработка: " << hoursWorked << " ч | P="

                  << powerConsumption\(\) << " кВт\\n";

    \}

protected:

    virtual void performTaskImpl\(const Task& task\) \{

        std::cout << "  → " << invNumber << " \(" << typeName\(\)

                  << "\) выполняет: " << task\.description\(\) << "\\n";

    \}

\};

class WheeledRobot : public Robot \{

    double payloadKg, maxSpeedMps;

public:

    WheeledRobot\(std::string inv, std::string m, int y, double p, double s\)

        : Robot\(std::move\(inv\), std::move\(m\), y\), payloadKg\(p\), maxSpeedMps\(s\) \{\}

    double powerConsumption\(\) const override \{ return 0\.5 \+ payloadKg \* 0\.01; \}

    std::string typeName\(\) const override \{ return "Колёсная платформа"; \}

    RobotType type\(\) const override \{ return RobotType::Wheeled; \}

\};

class ManipulatorRobot : public Robot \{

    double armReachM; int dof;

public:

    ManipulatorRobot\(std::string inv, std::string m, int y, double r, int d\)

        : Robot\(std::move\(inv\), std::move\(m\), y\), armReachM\(r\), dof\(d\) \{\}

    double powerConsumption\(\) const override \{ return 0\.8 \+ dof \* 0\.05; \}

    std::string typeName\(\) const override \{ return "Манипулятор"; \}

    RobotType type\(\) const override \{ return RobotType::Manipulator; \}

\};

class DroneRobot : public Robot \{

    double flightTimeMin, maxAltitudeM;

public:

    DroneRobot\(std::string inv, std::string m, int y, double ft, double alt\)

        : Robot\(std::move\(inv\), std::move\(m\), y\), flightTimeMin\(ft\), maxAltitudeM\(alt\) \{\}

    double powerConsumption\(\) const override \{ return 1\.2 \+ maxAltitudeM \* 0\.02; \}

    std::string typeName\(\) const override \{ return "Дрон"; \}

    RobotType type\(\) const override \{ return RobotType::Drone; \}

\};

class MaintenanceRecord \{

    std::string date, workType, robotId, operatorId, comment;

public:

    MaintenanceRecord\(std::string d, std::string wt, std::string rid,

                      std::string oid, std::string c = ""\)

        : date\(std::move\(d\)\), workType\(std::move\(wt\)\),

          robotId\(std::move\(rid\)\), operatorId\(std::move\(oid\)\),

          comment\(std::move\(c\)\) \{\}

    void print\(\) const \{

        std::cout << "  " << date << " | робот " << robotId

                  << " | " << workType << " | исполнитель " << operatorId;

        if \(\!comment\.empty\(\)\) std::cout << " | " << comment;

        std::cout << "\\n";

    \}

    std::string getDate\(\) const \{ return date; \}

\};

template <typename T>

class Repository \{

    std::vector<T> items;                     

public:

    void add\(T item\) \{ items\.push\_back\(std::move\(item\)\); \}

    std::size\_t size\(\) const \{ return items\.size\(\); \}

    bool empty\(\) const \{ return items\.empty\(\); \}

    template <typename Pred>

    T\* findFirst\(Pred pred\) \{

        auto it = std::find\_if\(items\.begin\(\), items\.end\(\), pred\);

        return it \!= items\.end\(\) ? &\(\*it\) : nullptr;

    \}

  

    template <typename Pred>

    std::size\_t countIf\(Pred pred\) const \{

        return std::count\_if\(items\.begin\(\), items\.end\(\), pred\);

    \}

    template <typename Cmp>

    void sortBy\(Cmp cmp\) \{ std::sort\(items\.begin\(\), items\.end\(\), cmp\); \}

    template <typename Func>

    void forEach\(Func f\) const \{ std::for\_each\(items\.begin\(\), items\.end\(\), f\); \}

    auto begin\(\)       \{ return items\.begin\(\); \}

    auto end\(\)         \{ return items\.end\(\);   \}

    auto begin\(\) const \{ return items\.begin\(\); \}

    auto end\(\)   const \{ return items\.end\(\);   \}

\};

template <typename T>

T readValue\(const std::string& prompt\) \{

    T v\{\};

    while \(true\) \{

        std::cout << prompt;

        if \(std::cin >> v\) \{

            std::cin\.ignore\(std::numeric\_limits<std::streamsize>::max\(\), '\\n'\);

            return v;

        \}

        std::cin\.clear\(\);

        std::cin\.ignore\(std::numeric\_limits<std::streamsize>::max\(\), '\\n'\);

        std::cout << "  \! Некорректный ввод, повторите\.\\n";

    \}

\}

std::string readLine\(const std::string& prompt\) \{

    std::cout << prompt;

    std::string s;

    std::getline\(std::cin, s\);

    return s;

\}

template <typename Container, typename Printer>

void printAll\(const Container& c, Printer printer\) \{

    std::for\_each\(c\.begin\(\), c\.end\(\), printer\);

\}

void printMenu\(\) \{

    std::cout << "\\n=============== МЕНЮ ===============\\n"

              << "  1\. Добавить робота\\n"

              << "  2\. Показать всех роботов\\n"

              << "  3\. Найти робота по ID\\n"

              << "  4\. Сортировать роботов по наработке\\n"

              << "  5\. Добавить задачу\\n"

              << "  6\. Показать все задачи\\n"

              << "  7\. Назначить задачи свободным роботам\\n"

              << "  8\. Сводная статистика\\n"

              << "  9\. Зарегистрировать запись ТО\\n"

              << "  0\. Выход\\n"

              << "Выбор: ";

\}

int main\(\) \{

    Repository<std::unique\_ptr<Robot>>  fleet;

    Repository<std::unique\_ptr<Task>>   tasks;

    Repository<MaintenanceRecord>       maintenance;

    fleet\.add\(std::make\_unique<WheeledRobot>\("WR\-001", "Pioneer\-3", 2022, 20\.0, 1\.5\)\);

    fleet\.add\(std::make\_unique<ManipulatorRobot>\("MR\-001", "KUKA\-LBR", 2021, 0\.8, 7\)\);

    fleet\.add\(std::make\_unique<DroneRobot>\("DR\-001", "DJI\-M300", 2023, 45\.0, 300\.0\)\);

    int choice;

    while \(true\) \{

        printMenu\(\);

        if \(\!\(std::cin >> choice\)\) \{

            std::cin\.clear\(\);

            std::cin\.ignore\(std::numeric\_limits<std::streamsize>::max\(\), '\\n'\);

            continue;

        \}

        std::cin\.ignore\(std::numeric\_limits<std::streamsize>::max\(\), '\\n'\);

        switch \(choice\) \{

        case 1: \{   

            auto type = readValue<int>\("  Тип \(1\-колёсная, 2\-манипулятор, 3\-дрон\): "\);

            auto id    = readLine\("  Инв\. номер: "\);

            auto model = readLine\("  Модель: "\);

            auto year  = readValue<int>\("  Год: "\);

            std::unique\_ptr<Robot> r;

            if \(type == 1\) \{

                double p = readValue<double>\("  Грузоподъёмность \(кг\): "\);

                double s = readValue<double>\("  Скорость \(м/с\): "\);

                r = std::make\_unique<WheeledRobot>\(id, model, year, p, s\);

            \} else if \(type == 2\) \{

                double reach = readValue<double>\("  Вылет \(м\): "\);

                int dof = readValue<int>\("  Степеней свободы: "\);

                r = std::make\_unique<ManipulatorRobot>\(id, model, year, reach, dof\);

            \} else if \(type == 3\) \{

                double ft  = readValue<double>\("  Время полёта \(мин\): "\);

                double alt = readValue<double>\("  Макс\. высота \(м\): "\);

                r = std::make\_unique<DroneRobot>\(id, model, year, ft, alt\);

            \}

            if \(r\) \{

                fleet\.add\(std::move\(r\)\);

                std::cout << "   Робот добавлен\.\\n";

            \} else \{

                std::cout << "  \! Неизвестный тип, отмена\.\\n";

            \}

            break;

        \}

        case 2:   

            std::cout << "\\n\-\-\- Парк роботов \-\-\-\\n";

            fleet\.forEach\(\[\]\(const auto& r\) \{ r\->printInfo\(\); \}\);

            break;

        case 3: \{   

            auto id = readLine\("  ID робота: "\);

            auto p = fleet\.findFirst\(\[&id\]\(const auto& r\) \{ return r\->getId\(\) == id; \}\);

            if \(p\) \(\*p\)\->printInfo\(\);

            else   std::cout << "  \! Робот с ID " << id << " не найден\.\\n";

            break;

        \}

        case 4:     

            fleet\.sortBy\(\[\]\(const auto& a, const auto& b\) \{

                return a\->getHoursWorked\(\) > b\->getHoursWorked\(\);

            \}\);

            std::cout << "  ✔ Отсортировано\. Текущий порядок:\\n";

            fleet\.forEach\(\[\]\(const auto& r\) \{ r\->printInfo\(\); \}\);

            break;

        case 5: \{ 

            auto type = readValue<int>\("  Тип \(1\-инспекция, 2\-перемещение, 3\-патруль\): "\);

            auto id    = readValue<int>\("  Идентификатор: "\);

            auto prio  = readValue<int>\("  Приоритет \(1\.\.10\): "\);

            auto dur   = readValue<int>\("  Длительность \(мин\): "\);

            std::unique\_ptr<Task> t;

            if \(type == 1\) \{

                auto zone = readLine\("  Зона: "\);

                t = std::make\_unique<InspectionTask>\(id, prio, dur, zone\);

            \} else if \(type == 2\) \{

                double w = readValue<double>\("  Вес объекта \(кг\): "\);

                t = std::make\_unique<PickAndPlaceTask>\(id, prio, dur, w\);

            \} else if \(type == 3\) \{

                auto area = readLine\("  Зона патрулирования: "\);

                t = std::make\_unique<PatrolTask>\(id, prio, dur, area\);

            \}

            if \(t\) \{

                tasks\.add\(std::move\(t\)\);

                std::cout << "  ✔ Задача добавлена\.\\n";

            \}

            break;

        \}

        case 6:    

            std::cout << "\\n\-\-\- Задачи \-\-\-\\n";

            tasks\.forEach\(\[\]\(const auto& t\) \{ t\->print\(\); \}\);

            break;

        case 7:     

            std::cout << "\\n\-\-\- Назначение задач \-\-\-\\n";

            tasks\.forEach\(\[&fleet\]\(const auto& t\) \{

                if \(t\->getStatus\(\) \!= TaskStatus::New\) return;

                auto p = fleet\.findFirst\(\[&t\]\(const auto& r\) \{

                    return r\->getStatus\(\) == RobotStatus::Free &&

                           t\->isAssignable\(r\->type\(\)\);

                \}\);

                if \(p\) \{

                    t\->assign\(\(\*p\)\->getId\(\)\);

                    \(\*p\)\->performTask\(\*t\);

                    t\->complete\(\);

                \} else \{

                    std::cout << "  \! Нет свободного робота для \#" << t\->getId\(\) << "\\n";

                \}

            \}\);

            break;

        case 8: \{   

            std::cout << "\\n\-\-\- Статистика \-\-\-\\n"

                      << "  Всего роботов: " << fleet\.size\(\) << "\\n";

            auto freeCnt = fleet\.countIf\(\[\]\(const auto& r\) \{

                return r\->getStatus\(\) == RobotStatus::Free;

            \}\);

            std::cout << "  Свободных роботов: " << freeCnt << "\\n";

         

            double totalHours = std::accumulate\(

                fleet\.begin\(\), fleet\.end\(\), 0\.0,

                \[\]\(double s, const auto& r\) \{ return s \+ r\->getHoursWorked\(\); \}\);

            std::cout << "  Суммарная наработка: " << totalHours << " ч\\n";

           

            std::map<std::string, int> byStatus;

            for \(const auto& r : fleet\) byStatus\[toString\(r\->getStatus\(\)\)\]\+\+;

            std::cout << "  По статусам:\\n";

            for \(const auto& \[st, cnt\] : byStatus\)

                std::cout << "    " << st << ": " << cnt << "\\n";

            auto doneCnt = tasks\.countIf\(\[\]\(const auto& t\) \{

                return t\->getStatus\(\) == TaskStatus::Done;

            \}\);

            std::cout << "  Выполнено задач: " << doneCnt

                      << " из " << tasks\.size\(\) << "\\n";

            break;

        \}

        case 9: \{   

            auto date = readLine\("  Дата \(YYYY\-MM\-DD\): "\);

            auto wt   = readLine\("  Вид работ: "\);

            auto rid  = readLine\("  ID робота: "\);

            auto oid  = readLine\("  ID исполнителя: "\);

            maintenance\.add\(MaintenanceRecord\(date, wt, rid, oid\)\);

            auto p = fleet\.findFirst\(\[&rid\]\(const auto& r\) \{ return r\->getId\(\) == rid; \}\);

            if \(p\) \(\*p\)\->setStatus\(RobotStatus::Maintenance\);

            std::cout << "  ✔ Запись ТО добавлена\.\\n";

            std::cout << "\\n\-\-\- Журнал ТО \-\-\-\\n";

            maintenance\.forEach\(\[\]\(const auto& m\) \{ m\.print\(\); \}\);

            break;

        \}

        case 0:

            std::cout << "Выход\.\\n";

            return 0;

        default:

            std::cout << "  \! Неизвестный пункт меню\.\\n";

        \}

    \}

\}

__3\. Интерфейс программы__

3\.1\. Общая характеристика

Интерфейс — консольный, диалоговый\. Пользователю последовательно выводится меню, вводится номер пункта, выполняется действие, выводится результат\. Ввод чисел сопровождается валидацией: при некорректном вводе программа запрашивает значение повторно\.

3\.2 Пункты меню

Таблица 3\.1 \- Пункты меню и их назначение

__№__

__Пункт__

__Что делает__

__Использованные средства STL/обобщённого программирования__

1

Добавить робота

Диалог добавления робота любого типа с вводом специфичных полей

readValue<T>, Repository<unique\_ptr<Robot>>::add, unique\_ptr, make\_unique

2

Показать всех роботов

Печать списка роботов с наработкой и типом

Repository::forEach \+ std::for\_each

3

Найти по ID

Поиск робота по инвентарному номеру

Repository::findFirst \+ std::find\_if, лямбда\-предикат

4

Сортировать по наработке

Сортировка парка по убыванию наработки

Repository::sortBy \+ std::sort, лямбда\-компаратор

5

Добавить задачу

Диалог добавления задачи \(инспекция/перемещение/патруль\)

readValue<T>, Repository<unique\_ptr<Task>>::add

6

Показать задачи

Печать всех задач

Repository::forEach

7

Назначить задачи

Автоподбор свободного робота нужного типа под каждую новую задачу

findFirst, isAssignable, полиморфный performTask

8

Сводная статистика

Подсчёт свободных роботов, суммарной наработки, задач по статусам

std::accumulate, std::count\_if, std::map

9

Зарегистрировать ТО

Ввод записи ТО, перевод робота в статус «на ТО»

Repository<MaintenanceRecord>, findFirst, setStatus

0

Выход

Завершение программы

—

3\.3 Пример сеанса работы

__![](data:image/png;base64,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)__

3\.4\. Пример работы сортировки

![](data:image/png;base64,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)

3\.5\. Пример работы с ТО

![](data:image/png;base64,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) 

__4\. Вывод__

Освоены методы обобщённого программирования:

разработан шаблонный класс Repository<T>, реализующий типовое хранилище сущностей — один и тот же класс применён для хранения роботов \(T = std::unique\_ptr<Robot>\), задач \(T = std::unique\_ptr<Task>\) и записей ТО \(T = MaintenanceRecord\), что демонстрирует практическую пользу шаблонов;

написаны шаблонные функции readValue<T> \(безопасный ввод значений разных типов с валидацией\) и printAll<Container, Printer> \(обобщённый вывод контейнера через переданный «принтер»\);

шаблонные методы findFirst, countIf, sortBy, forEach позволяют работать с любым содержимым хранилища\.

Использована стандартная библиотека C\+\+:

контейнеры: std::vector \(внутри Repository\), std::map \(счётчики по статусам в статистике\), std::unique\_ptr \(владение полиморфными объектами\);

алгоритмы: std::sort \(сортировка парка по наработке\), std::find\_if \(поиск по ID\), std::count\_if \(подсчёт свободных роботов и выполненных задач\), std::accumulate \(суммарная наработка\), std::for\_each \(печать/обход списков\);

лямбда\-выражения и std::function — для передачи предикатов и компараторов в обобщённые методы\.

Реализован полноценный консольный интерфейс с меню на 10 пунктов, валидацией ввода и обработкой некорректных данных \(повторный запрос значения\)\. Интерфейс демонстрирует практическое применение обобщённых алгоритмов: все операции с хранилищами выполняются через Repository<T> и стандартные алгоритмы, без ручных циклов, что сокращает дублирование кода\.


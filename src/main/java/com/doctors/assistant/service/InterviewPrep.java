package com.doctors.assistant.service;



import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import com.doctors.assistant.entity.Employee;

public class InterviewPrep {
public static void main(String[] args){
    List<Employee> list= new ArrayList<>();

    list.add(new Employee(1,"Abc",20000,"IT"));
    list.add(new Employee(2,"Abcef",10000,"IT"));
    list.add(new Employee(4,"qwer",40000,"Non-IT"));
    list.add(new Employee(1,"Aoiuy",10000,"IT"));

   // Sort employees by salary
    List<Employee> list2=list.stream().sorted(Comparator.comparing(e->e.getSalary())).toList().reversed();
    //System.out.println(list2);
//Max salary employee
    Employee emp=list.stream().sorted(Comparator.comparing(e->e.getSalary())).toList().reversed().getFirst();
//System.out.println(emp);
//sort employees by name
List<Employee> list3=list.stream().sorted(Comparator.comparing(e->e.getEmployeeName())).toList();
   // System.out.println(list3);

    Optional<Employee> emp2=list.stream().sorted(Comparator.comparing(Employee::getSalary).reversed()).skip(1).findFirst();
   // System.out.println(emp2.get().getEmployeeName());
//group by department and count
   Map<String,Long> map =list.stream().collect(Collectors.groupingBy(Employee::getDepartment,Collectors.counting()));
   //System.out.println(map);
//group by department and its employee names
   Map<String,List<String>> map2=list.stream().collect(Collectors.groupingBy(Employee::getDepartment,Collectors.mapping(Employee::getEmployeeName, Collectors.toList())));

   //System.out.print(map2);

List<Integer> list4= new ArrayList<>(Arrays.asList(2,4,3,5,7,6,8));

Integer i =list4.stream().sorted(Comparator.reverseOrder()).skip(1).findFirst().get();
//System.out.println(i );

list4= list4.stream().filter(n->n%2==0).toList();

//System.out.println(list4);

list4.stream().sorted(Comparator.reverseOrder()).skip(1).findFirst().get();

int [] nums ={2,5,3,1,1,6};
//
Map<String,Long> map1=list.stream().collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));

    for(Entry<String, Long> map3:map1.entrySet()){
        System.out.println(map3.getKey()+"->"+map3.getValue());
    }
}
}

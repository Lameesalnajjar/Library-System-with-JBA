/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.JpaUtility;
import models.Student;
import javax.persistence.EntityManager;
import java.util.List;

public class StudentDAO {

    public List<Integer> getAllStudentsids() {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            return em.createQuery("SELECT s.studentId FROM Student s", Integer.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Student findById(int id) {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            return em.find(Student.class, id);
        } finally {
            em.close();
        }
    }
}
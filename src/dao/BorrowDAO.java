/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.JpaUtility;
import models.Borrow;
import javax.persistence.EntityManager;
import java.util.List;

public class BorrowDAO {

    public List<Borrow> findAll() {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            return em.createQuery("SELECT b FROM Borrow b", Borrow.class).getResultList();
        } finally {
            em.close();
        }
    }

    public boolean insertOne(Borrow borrow) {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            em.getTransaction().begin(); 
            em.persist(borrow);          
            em.getTransaction().commit(); 
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close(); 
        }
    }

    public boolean updateOne(Borrow borrow) {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(borrow); 
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean deleteOne(Borrow borrow) {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            em.getTransaction().begin();
            Borrow managedBorrow = em.merge(borrow); 
            em.remove(managedBorrow);                
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public List<Borrow> findCurrentBorrowed() {
    javax.persistence.EntityManager em = config.JpaUtility.getEntityManager();
    try {
        return em.createQuery("SELECT b FROM Borrow b WHERE b.status = :status", Borrow.class)
                 .setParameter("status", "Borrowed")
                 .getResultList();
    } finally {
        em.close();
    }
}


    public List<Borrow> searchByStudentAndBook(Integer studentId, Integer bookId) {
    javax.persistence.EntityManager em = config.JpaUtility.getEntityManager();
    try {
        String jpql = "SELECT b FROM Borrow b WHERE b.student.studentId = :studentId AND b.book.bookId = :bookId";
        return em.createQuery(jpql, Borrow.class)
                 .setParameter("studentId", studentId)
                 .setParameter("bookId", bookId)
                 .getResultList();
    } finally {
        em.close();
    }
}
}
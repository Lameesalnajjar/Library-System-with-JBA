/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.JpaUtility;
import models.Book;
import javax.persistence.EntityManager;
import java.util.List;

public class BookDAO {
    
    public List<Integer> getAllbooksids() {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            return em.createQuery("SELECT b.bookId FROM Book b", Integer.class).getResultList();
        } finally {
            em.close(); 
        }
    }

    public Book findById(int id) {
        EntityManager em = JpaUtility.getEntityManager();
        try {
            return em.find(Book.class, id);
        } finally {
            em.close();
        }
    }
}
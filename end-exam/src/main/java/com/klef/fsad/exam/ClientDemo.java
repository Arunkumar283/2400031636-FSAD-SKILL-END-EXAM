package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.Date;

public class ClientDemo {

    public static void main(String[] args) {
        SessionFactory sessionFactory = null;
        try {
            // Configure Hibernate
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");
            
            sessionFactory = configuration.buildSessionFactory();
            
            Integer insertedId = null;

            // I. Insert operation
            Session session = sessionFactory.openSession();
            Transaction transaction = session.beginTransaction();
            
            try {
                Payment payment = new Payment();
                payment.setName("Test User");
                payment.setDate(new Date());
                payment.setStatus("Success");
                payment.setAmount(100.50);
                
                // Save using session.save()
                insertedId = (Integer) session.save(payment);
                transaction.commit();
                
                System.out.println("Record Inserted Successfully");
            } catch (Exception e) {
                if (transaction != null) {
                    transaction.rollback();
                }
                e.printStackTrace();
            } finally {
                session.close();
            }
            
            // II. Delete operation using HQL
            if (insertedId != null) {
                Session deleteSession = sessionFactory.openSession();
                Transaction deleteTransaction = deleteSession.beginTransaction();
                
                try {
                    // HQL: delete from Payment where id = :pid
                    Query query = deleteSession.createQuery("delete from Payment where id = :pid");
                    
                    // Use named parameter :pid
                    query.setParameter("pid", insertedId);
                    
                    // Execute using executeUpdate()
                    int result = query.executeUpdate();
                    deleteTransaction.commit();
                    
                    if (result > 0) {
                        System.out.println("Record Deleted Successfully");
                    } else {
                        System.out.println("Record Not Found");
                    }
                } catch (Exception e) {
                    if (deleteTransaction != null) {
                        deleteTransaction.rollback();
                    }
                    e.printStackTrace();
                } finally {
                    deleteSession.close();
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (sessionFactory != null) {
                // Close SessionFactory
                sessionFactory.close();
            }
        }
    }
}

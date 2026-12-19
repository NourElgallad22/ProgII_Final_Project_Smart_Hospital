/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.service;

/**
 *
 * @author layla-bahey
 */


public class DashboardMetrics {
    public int registeredPatients;
    public int appointmentsToday;
    public int completedToday;
    public int cancelledToday;
    public int waitingCount;
    public double revenueToday;
    public double[] weeklyRevenue = new double[7];   // Mon..Sun
}
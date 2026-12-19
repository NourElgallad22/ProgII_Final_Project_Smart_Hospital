/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;

/**
 *
 * @author microsoft
 */
public class PharmAccessDeco extends UserAccessDecorator{

    public PharmAccessDeco(UserAccess wrapped) {
        super(wrapped);
    }

    @Override
    public void checkCanDispense() throws UnauthorizedAccess {
        // Permitted for Pharmacists
    }
    
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.omnihomemanager;

/**
 *
 * @author Arda KILIC
 */
public interface UserPermissions {
    boolean canControlDevice();
    boolean canAddDevice();
    boolean canViewLogs();
    boolean canManageUsers();
}


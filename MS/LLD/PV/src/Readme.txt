Design a low-level system for validating passwords that can apply different validation rules based on user roles (e.g., admin, regular user, super admin).

Your design should prioritize extensibility, allowing for easy addition of new roles and corresponding password rules without modifying existing code. Consider common password complexity requirements (minimum length, special characters, numbers, uppercase/lowercase).

Requirements:
Role-Based Validation: Implement different password validation logic for at least three distinct user roles (e.g., 'admin', 'regular', 'super_admin').
Extensibility: The system should be easy to extend with new roles and their specific validation rules.
Configurable Rules: Individual validation rules (e.g., minimum length, requirement for special characters, numbers) should be configurable per role.
Clear API: Design an intuitive API for performing password validation given a password string and a user role.
Feedback: The system should return clear feedback on which rules were violated if validation fails.


Approach

Rule - name, description, boolean followed(String password)
Policy - Role,List<Rule>
System - Map<RoleString,Policy>
Validation Result -
Main - result = system.validatePassword(String password,String role);

Follow up =
global rule - valid for all roles.

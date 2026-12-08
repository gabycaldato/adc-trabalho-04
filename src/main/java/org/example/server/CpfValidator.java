package org.example.server;

public class CpfValidator {
    public boolean valid(String cpf){
        if(cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1){
            return false;
        }

        int val1 = 0, val2 = 0, k = 11;
        for(int i = 0; i < 9; i++){
            val2 += Character.getNumericValue(cpf.charAt(i)) * k;
            k--;
            val1 += Character.getNumericValue(cpf.charAt(i)) * k;
        }

        int resto = (val1 * 10 % 11) % 10;
        val2 += resto * 2;
        int resto2 = (val2 * 10 % 11) % 10;

        return resto == Character.getNumericValue(cpf.charAt(9)) && resto2 == Character.getNumericValue(cpf.charAt(10));
    }
}

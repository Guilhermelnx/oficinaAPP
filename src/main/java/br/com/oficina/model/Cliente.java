package br.com.oficina.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 20)
    private String telefone;

    @Column(unique = true, length = 18)
    private String cpfCnpj;

    @OneToMany(
            mappedBy = "cliente",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Veiculo> veiculos = new ArrayList<>();

    public Cliente() {
    }

    public Cliente(String nome, String telefone, String cpfCnpj) {
        setNome(nome);
        setTelefone(telefone);
        setCpfCnpj(cpfCnpj);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do cliente é obrigatório."
            );
        }

        if (nome.length() > 120) {
            throw new IllegalArgumentException(
                    "O nome deve ter até 120 caracteres."
            );
        }

        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        if (telefone != null && telefone.length() > 20) {
            throw new IllegalArgumentException(
                    "O telefone deve ter até 20 caracteres."
            );
        }

        this.telefone = telefone;
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public void setCpfCnpj(String cpfCnpj) {
        if (cpfCnpj != null && cpfCnpj.length() > 18) {
            throw new IllegalArgumentException(
                    "O CPF/CNPJ deve ter até 18 caracteres."
            );
        }

        this.cpfCnpj = cpfCnpj;
    }

    public List<Veiculo> getVeiculos() {
        return veiculos;
    }

    public void adicionarVeiculo(Veiculo veiculo) {
        veiculo.setCliente(this);

        if (!veiculos.contains(veiculo)) {
            veiculos.add(veiculo);
        }
    }
}
package ma.gestionformation.gestionformation.modele;

public class Student {
    private String id;
    private String name;
    private float moyenne;
    private String formationId;

    public Student(String id, String name, float moyenne, String formationId) {
        this.id = id;
        this.name = name;
        this.moyenne = moyenne;
        this.formationId = formationId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getMoyenne() {
        return moyenne;
    }

    public void setMoyenne(float moyenne) {
        this.moyenne = moyenne;
    }

    public String getFormationId() {
        return formationId;
    }

    public void setFormationId(String formationId) {
        this.formationId = formationId;
    }

    public void validate() throws ValidationException {
        if (Float.isNaN(moyenne)) {
            throw new ValidationException("La moyenne est obligatoire.");
        }
        if (moyenne < 0 || moyenne > 20) {
            throw new ValidationException("La moyenne doit être comprise entre 0 et 20.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("L'identifiant est obligatoire.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Le nom est obligatoire.");
        }
    }
}

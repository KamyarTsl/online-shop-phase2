package ir.aut.shop.model;

/** Identified product category with a validated name. */
public final class Category {
  private final String id;
  private final String name;
  private final boolean active;

  public Category(String id, String name, boolean active) {

    id = Rules.text(id, "Category id", Rules.MAX_ID_LENGTH);
    name = Rules.text(name, "Category name", Rules.MAX_NAME_LENGTH);
    this.id = id;
    this.name = name;
    this.active = active;
  }

  public String id() {
    return id;
  }

  public String name() {
    return name;
  }

  public boolean active() {
    return active;
  }

  @Override
  public String toString() {
    return "Category[" + "id=" + id + ", " + "name=" + name + ", " + "active=" + active + "]";
  }
}

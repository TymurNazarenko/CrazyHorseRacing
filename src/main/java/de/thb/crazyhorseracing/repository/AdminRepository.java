package de.thb.crazyhorseracing.repository;

import de.thb.crazyhorseracing.entity.Admin;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.RepositoryDefinition;

@RepositoryDefinition(domainClass = Admin.class, idClass = String.class)
public interface AdminRepository extends CrudRepository<Admin, String> {
}

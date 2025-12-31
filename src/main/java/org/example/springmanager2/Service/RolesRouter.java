package org.example.springmanager2.Service;

import lombok.Getter;
import org.example.springmanager2.Entity.Enums.ROLES;
import org.example.springmanager2.Entity.Personne;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Getter
public class RolesRouter {

    private final Map<ROLES, CommonService> mappedServices;

    public RolesRouter(List<CommonService> commonServices) {
        System.out.println("RolesRouter constructor, commonServices=" + commonServices);

        this.mappedServices = new HashMap<>();

        for (CommonService service : commonServices) {
            mappedServices.put(service.supports(), service);
        }
    }

    private CommonService getService(ROLES role) {
        CommonService service = mappedServices.get(role);
        if (service == null) {
            throw new RuntimeException("No service found for role: " + role);
        }
        return service;
    }

    public Authentication authenticate(ROLES role, Authentication auth)
            throws AuthenticationException {
        return getService(role).authentication(auth);
    }

    public void create(ROLES role, Personne p) {
        System.out.println("in create roles router");
        getService(role).create(p);
    }

    public void delete(ROLES role, String code) {
        getService(role).delete(code);
    }

    public void modify(ROLES role, Personne p) {
        getService(role).modify(p);
    }

    public UserDetails load(ROLES role, String userEmail) {
        return getService(role).loadUserByUsername(userEmail);
    }

    public UserDetails loadByEmail(String userEmail) {
        UserDetails user;
        for (ROLES role : ROLES.values()) {
            try {
                user = load(role, userEmail);
                if (user != null) {
                    return user;
                }
            } catch (Exception ignored) {
                // role not supported → ignore
            }
        }
        return null;
    }

    public List<? extends Personne> getAll(ROLES role) {
        return getService(role).getAll();
    }

    public Page<? extends Personne> getSome(ROLES role, String name, Pageable page) {
        return getService(role).getSome(name, page);
    }
}

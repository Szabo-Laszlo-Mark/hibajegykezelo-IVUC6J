package hu.unideb.inf.hibajegykezelo.security;

import hu.unideb.inf.hibajegykezelo.entity.Felhasznalo;
import hu.unideb.inf.hibajegykezelo.repository.FelhasznaloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FelhasznaloUserDetailsService implements UserDetailsService {

    private final FelhasznaloRepository felhasznaloRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Felhasznalo felhasznalo = felhasznaloRepository.findByFelhasznalonev(username)
                .orElseThrow(() -> new UsernameNotFoundException("Nem található felhasználó: " + username));

        return User.builder()
                .username(felhasznalo.getFelhasznalonev())
                .password(felhasznalo.getJelszo())
                .disabled(!felhasznalo.isAktiv())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + felhasznalo.getSzerepkor().getNev())))
                .build();
    }
}

package ma.emsi.reparation.portailclient.service;

import entity.Ticket;
import ma.emsi.reparation.portailclient.dao.TicketDao;

public class GestionPortail implements IGestionPortail {

    private TicketDao dao = new TicketDao();

    @Override
    public Ticket rechercher(String code) throws Exception {
        return dao.trouverParCode(code.trim().toUpperCase())
                .orElseThrow(() -> new Exception("Ticket n'existe pas !"));
    }
}

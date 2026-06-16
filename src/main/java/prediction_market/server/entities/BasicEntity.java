package prediction_market.server.entities;

import java.util.Date;

public class BasicEntity {
    private int id;
    private Date creationDate;
    private Date modifyDate;

    public BasicEntity() {
        this.creationDate = new Date();
        this.modifyDate = new Date();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public Date getModifyDate() {
        return modifyDate;
    }

    public void setModifyDate(Date modifyDate) {
        this.modifyDate = modifyDate;
    }
}

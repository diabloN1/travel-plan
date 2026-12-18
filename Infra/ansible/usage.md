# Usage

## Setup

first time install ansible collections
```bash
ansible-playbook playbooks/install-collections.yml
```

## Databases

### Deploy DBs
```bash
ansible-playbook playbooks/deploy-databases.yml
```

### Down DBs

**Keep volumes (default):**

```bash
ansible-playbook playbooks/stop-databases.yml
```

**Delete volumes:**

```bash
ansible-playbook playbooks/stop-databases.yml -e remove_db_volumes=true
```

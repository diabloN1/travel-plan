# Usage

## Setup

Install Ansible, Podman, and a Compose provider supported by Podman (`podman compose version` should succeed). No Docker Compose v2 plugin or Docker API socket is required.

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

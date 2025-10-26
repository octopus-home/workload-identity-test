How to use
---
Prerequisite
+ Create an Azure account
+ Cloud shell is ready

Before run
---
After git clone this repo, <span style='color: red;'><b>change the MySQL password in <u>docker-compose.yml</u> file</b></span>, and corresponding variables in <b>variables.tf</b> to avoid name crash.

script
---
```
az aks create --resource-group=m01g --name=m01aks --attach-acr m01registry --dns-name-prefix=m01akskubernetes --generate-ssh-keys
az aks show -g m01g -n m01aks
az aks get-credentials --resource-group=m01g --name=m01aks --overwrite-existing
az aks update  --resource-group m01g --name m01aks --enable-oidc-issuer --enable-workload-identity
az aks show --name m01aks --resource-group m01g  --query oidcIssuerProfile.issuerUrl  --output tsv

--https://eastasia.oic.prod-aks.azure.com/1c3c70bc-fa11-4e2f-a4dc-ca121a56746f/84e848d0-b59f-45ae-8036-e0dd55fda935/

kubectl run workload-identity--image=m01registry.azurecr.io/workload-identity:v0

kubectl expose pod workload-identity --type=LoadBalancer --port=80 --target-port=8080


networkWatchers
az group deployment list --resource-group NetworkWatcherRG --query "[?properties.targetResourceGroup=='NetworkWatcherRG'].{Name:name, Timestamp:properties.timestamp}"

az acr login --name m01registry --resource-group m01g
az acr repository delete --name m01registry --image workload-identity

docker build -t m01registry.azurecr.io/workload-identity .
docker push m01registry.azurecr.io/workload-identity


kubectl run workload-identity --image=m01registry.azurecr.io/workload-identity
kubectl expose pod workload-identity --type=LoadBalancer --port=80 --target-port=8080

kubectl run workload-identity --image=m01registry.azurecr.io/workload-identity --env="dbspn=726e2f44-b628-44c8-b726-720c29886427"
kubectl patch pod workload-identity -p '{"metadata":{"labels":{"azure.workload.identity/use":"true"}}}'


cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: ServiceAccount
metadata:
  annotations:
    azure.workload.identity/client-id: dc83fab2-4763-4d94-a863-b898daf0ffb0
  name: workload-identity-sa
  namespace: default
EOF


cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: workload-identity
  namespace: default
  labels:
    azure.workload.identity/use: "true"
spec:
  serviceAccountName: workload-identity-sa
  containers:
    - image: m01registry.azurecr.io/workload-identity
      name: workload-identity
      env:
      - name: dbspn
        value: 726e2f44-b628-44c8-b726-720c29886427
EOF

kubectl expose pod workload-identity --type=LoadBalancer --port=80 --target-port=8080

"metadata":{"annotations":{},"labels":{"azure.workload.identity/use":"true"},"name":"workload-identity","namespace":"default"}

kubectl exec -it workload-identity --namespace=default -- /bin/bash
```
other
---


$oidForMI
az vm show -g m01g -n m01vm --query identity.principalId -o tsv   
6c1cf644-3cb9-4f85-8ceb-7c7db7bd1eb8

$serverSPOID
az ad sp list --filter "displayName eq 'm01aadapp'" --query '[0].id' -o tsv
e57d1c40-07c2-4583-a865-622984a753ed


https://learn.microsoft.com/en-us/entra/identity/managed-identities-azure-resources/assign-app-role-managed-identity-azure-cli?wt.mc_id=knowledgesearch_inproduct_copilot-in-azure#assign-a-managed-identity-access-to-another-application's-app-role-using-cli
az rest -m POST -u https://graph.microsoft.com/v1.0/servicePrincipals/$oidForMI/appRoleAssignments -b "{\"principalId\": \"$oidForMI\", \"resourceId\": \"$serverSPOID\",\"appRoleId\": \"$roleguid\"}"


az rest -m POST -u https://graph.microsoft.com/v1.0/servicePrincipals/6c1cf644-3cb9-4f85-8ceb-7c7db7bd1eb8/appRoleAssignments -b "{\"principalId\": \"6c1cf644-3cb9-4f85-8ceb-7c7db7bd1eb8\", \"resourceId\": \"e57d1c40-07c2-4583-a865-622984a753ed\",\"appRoleId\": \"3576a631-74e7-4b55-bd78-9e4a0dd092ca\"}"

